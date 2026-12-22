"""Adapt only generated platform runtime files. Unsupported filesystem use fails linking."""
from pathlib import Path
import shutil
from wasmtime_tool import ROOT

def prepare(directory, annotation_factory_headers=False, reject_project_filesystem=False, restore_class_roots=False, retain_monitors=False, align_heap=False, project_filesystem=False):
    if project_filesystem and reject_project_filesystem:
        raise ValueError('Filesystem cannot be enabled and rejected together')
    if retain_monitors and not restore_class_roots:
        raise ValueError('Monitor GC repair requires the validated class-root startup profile')
    directory = Path(directory)
    source = directory / 'all.c'
    code = source.read_text()
    for before, after in [('#include "fiber.c"', '#include "wasi_fiber.c"'),
                          ('#include "file.c"', '#include "wasi_project_file.c"' if project_filesystem else '#include "wasi_properties.c" /* File operations remain excluded. */')]:
        if code.count(before) != 1:
            raise RuntimeError(f'Unexpected TeaVM generated source: {before}')
        code = code.replace(before, after)
    if project_filesystem:
        # WASI libc resolves filesystem operations against the runtime's preopens.
        # The host must grant only a disposable /project directory.
        file_code = (directory / 'file.c').read_text()
        if file_code.count('#include <pwd.h>') != 1:
            raise RuntimeError('Unexpected TeaVM file implementation')
        file_code = file_code.replace('#include <pwd.h>', '')
        start = file_code.index('int32_t teavm_file_homeDirectory(')
        end = file_code.index('int32_t teavm_file_isFile(', start)
        file_code = file_code[:start] + '''static int32_t teavm_wasi_projectDirectory(char16_t** result) {
    int32_t length;
    *result = teavm_mbToChar16("/project", &length);
    if (*result == NULL) abort();
    return length;
}
int32_t teavm_file_homeDirectory(char16_t** result) { return teavm_wasi_projectDirectory(result); }
int32_t teavm_file_workDirectory(char16_t** result) { return teavm_wasi_projectDirectory(result); }
int32_t teavm_file_tempDirectory(char16_t** result) { return teavm_wasi_projectDirectory(result); }
''' + file_code[end:]
        (directory / 'wasi_project_file.c').write_text(file_code)
    if annotation_factory_headers:
        # TeaVM's C annotation-array factory intrinsic emits the factory address
        # without including its implementor header. Declare annotation carriers
        # before the amalgamated C units so their alphabetical order is immaterial.
        headers = sorted((directory / 'classes').rglob('*@d@d_impl.h'))
        if not headers: raise RuntimeError('No generated annotation implementor headers')
        (directory / 'wasi_annotation_headers.h').write_text(''.join(
            '#include "' + p.relative_to(directory).as_posix() + '"\n' for p in headers))
        first_include = code.index('#include ')
        code = code[:first_include] + '#include "wasi_annotation_headers.h"\n' + code[first_include:]
    if reject_project_filesystem:
        shutil.copyfile(ROOT / 'runtime/wasi_angular_files.c', directory / 'wasi_angular_files.c')
        code += '\n#include "wasi_angular_files.c"\n'
    (directory / 'wasi_all.c').write_text(code)
    shutil.copyfile(ROOT / 'runtime/wasi_fiber.c', directory / 'wasi_fiber.c')
    shutil.copyfile(ROOT / 'runtime/wasi_properties.c', directory / 'wasi_properties.c')
    memory = (directory / 'memory.c').read_text()
    if memory.count('#if defined(__EMSCRIPTEN__)') != 1:
        raise RuntimeError('Unexpected TeaVM memory implementation')
    memory = memory.replace('#if TEAVM_UNIX', '#if TEAVM_UNIX && !defined(__wasi__)', 1)
    memory = memory.replace('#if defined(__EMSCRIPTEN__)',
                            '#if defined(__wasi__)\n#include "wasi_memory.h"\n#elif defined(__EMSCRIPTEN__)')
    (directory / 'wasi_memory.c').write_text(memory)
    shutil.copyfile(ROOT / 'runtime/wasi_memory.h', directory / 'wasi_memory.h')
    if code.count('#include "memory.c"') != 1:
        raise RuntimeError('Unexpected TeaVM memory include')
    (directory / 'wasi_all.c').write_text(code.replace('#include "memory.c"', '#include "wasi_memory.c"'))
    # TeaVM packs class addresses by shifting three bits. On wasm32 the vtable
    # type can have a size not divisible by 8; align every pool slot, not just the array.
    array = (directory / 'arrayclass.c').read_text()
    replacements = {
        'static TEAVM_OBJECT_CLASS teavm_dynamicClassPool[TEAVM_DYNAMIC_CLASS_POOL_CAPACITY];':
            'typedef struct { alignas(8) TEAVM_OBJECT_CLASS value; } TeaVM_WasiClassSlot;\n'
            'static TeaVM_WasiClassSlot teavm_dynamicClassPool[TEAVM_DYNAMIC_CLASS_POOL_CAPACITY];',
        '&teavm_dynamicClassPool[teavm_dynamicClassPoolSize++]':
            '&teavm_dynamicClassPool[teavm_dynamicClassPoolSize++].value',
        '&teavm_dynamicClassPool[index].parent': '&teavm_dynamicClassPool[index].value.parent',
    }
    for before, after in replacements.items():
        if array.count(before) != 1:
            raise RuntimeError(f'Unexpected array-class pool: {before}')
        array = array.replace(before, after)
    (directory / 'wasi_arrayclass.c').write_text(array)
    source = directory / 'wasi_all.c'
    source.write_text(source.read_text().replace('#include "arrayclass.c"', '#include "wasi_arrayclass.c"'))
    if restore_class_roots:
        # The experimental deep-vtable header copy runs after initClasses and
        # resets native `next` fields. Rebuild the complete root list before any
        # Java initialization, so GC retains and relocates cached Class objects.
        core = (directory / 'core.c').read_text()
        anchor = '    teavm_initStaticGcRoots();'
        if core.count(anchor) != 1: raise RuntimeError('Unexpected class root startup')
        core = core.replace(anchor, '''    int before = 0;
    for (TeaVM_Class* c = teavm_firstClass; c != NULL; c = c->next) {
        if (++before > teavm_classReferencesCount) abort();
    }
    teavm_firstClass = NULL;
    teavm_initClasses();
    int after = 0;
    for (TeaVM_Class* c = teavm_firstClass; c != NULL; c = c->next) {
        if (++after > teavm_classReferencesCount) abort();
    }
    fprintf(stderr, "WASI_CLASS_ROOTS before=%d after=%d expected=%d\\n", before, after, teavm_classReferencesCount);
    if (after != teavm_classReferencesCount) abort();
''' + anchor)
        if align_heap:
            core=core.replace(anchor, '''    for (TeaVM_Class* c = teavm_firstClass; c != NULL; c = c->next) {
        if (c->itemType == NULL && ((c->flags >> 4) & 15) == 0) c->size = (c->size + 7) & ~7;
    }
''' + anchor)
        (directory / 'wasi_core.c').write_text('#include <stdio.h>\n' + core)
        gc_path = directory / 'classes/org/teavm/runtime/GC.c'
        gc = gc_path.read_text()
        if align_heap:
            # Allocation, object metadata and compaction must agree on 8-byte
            # starts. C array access aligns absolute addresses for long/double.
            repairs = {
                'void* meth_otr_GC_alloc(int32_t teavm_local_1) {':
                    'void* meth_otr_GC_alloc(int32_t teavm_local_1) {\n    teavm_local_1 = (teavm_local_1 + 7) & ~7;',
                'return ((int32_t) (intptr_t) teavm_local_6);':
                    'return (((int32_t) (intptr_t) teavm_local_6) + 7) & ~7;',
            }
            for old,new in repairs.items():
                if gc.count(old) != 1: raise RuntimeError('Unexpected heap alignment layout: ' + old)
                gc=gc.replace(old,new)
        if retain_monitors:
            repairs = {
                'int32_t meth_otr_GC_markObjectData(void* teavm_local_1) {':
                    '''int32_t meth_otr_GC_markObjectData(void* teavm_local_1) {
    int32_t teavm_monitorYoung = meth_otr_GC_enqueueMark(TEAVM_UNPACK_MONITOR(((TeaVM_Object*) teavm_local_1)->hash));''',
                'return meth_otr_GC_markArray(teavm_local_2, teavm_local_1);':
                    'return teavm_monitorYoung | meth_otr_GC_markArray(teavm_local_2, teavm_local_1);',
                'return meth_otr_GC_markObject(teavm_local_2, teavm_local_1);':
                    'return teavm_monitorYoung | meth_otr_GC_markObject(teavm_local_2, teavm_local_1);',
                'void meth_otr_GC_updatePointers(void* teavm_local_1, void* teavm_local_2) {':
                    '''void meth_otr_GC_updatePointers(void* teavm_local_1, void* teavm_local_2) {
    TeaVM_Object* teavm_monitorOwner = (TeaVM_Object*) teavm_local_2;
    void* teavm_oldMonitor = TEAVM_UNPACK_MONITOR(teavm_monitorOwner->hash);
    if (teavm_oldMonitor != NULL) {
        teavm_monitorOwner->hash = TEAVM_PACK_MONITOR(meth_otr_GC_updatePointer(teavm_oldMonitor));
    }''',
            }
            for old,new in repairs.items():
                if gc.count(old) != 1: raise RuntimeError('Unexpected monitor GC layout: ' + old)
                gc=gc.replace(old,new)
        anchor = 'void meth_otr_GC_collectGarbageImpl(int32_t teavm_local_1) {'
        if gc.count(anchor) != 1: raise RuntimeError('Unexpected GC entry point')
        (gc_path.parent / 'wasi_GC.c').write_text('#include <stdio.h>\n' + gc.replace(anchor,
            anchor + '\n    fputs("WASI_GC_COLLECTION\\n", stderr);'))
        code = source.read_text()
        for old,new in [('#include "core.c"','#include "wasi_core.c"'),
                ('#include "classes/org/teavm/runtime/GC.c"','#include "classes/org/teavm/runtime/wasi_GC.c"')]:
            if code.count(old) != 1: raise RuntimeError('Unexpected runtime include: ' + old)
            code = code.replace(old,new)
        source.write_text(code)

if __name__ == '__main__':
    import sys
    prepare(sys.argv[1])
