/* Component generation writes to stdout. Project filesystem operations are
 * retained by shared generator code but must never execute in this profile. */
#include "file.h"
#include <stdio.h>
#include <stdlib.h>

static _Noreturn void teavm_wasi_rejectProjectFile(const char* operation) {
    fprintf(stderr, "WASI_UNSUPPORTED_PROJECT_FILESYSTEM: %s\n", operation);
    abort();
}
int32_t teavm_file_workDirectory(char16_t** result) {
    (void) result; teavm_wasi_rejectProjectFile("workDirectory");
}
int32_t teavm_file_isDir(char16_t* path, int32_t length) {
    (void) path; (void) length; teavm_wasi_rejectProjectFile("isDirectory");
}
int32_t teavm_file_isFile(char16_t* path, int32_t length) {
    (void) path; (void) length; teavm_wasi_rejectProjectFile("isFile");
}
int32_t teavm_file_createDirectory(char16_t* path, int32_t length) {
    (void) path; (void) length; teavm_wasi_rejectProjectFile("createDirectory");
}
