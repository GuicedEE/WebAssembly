#include "runtime.h"
#include "wasi_angular_files.c"
int main(int argc, char** argv) {
 char16_t* result;
 if(argc!=2) return 2;
 switch(argv[1][0]) {
 case '0': return teavm_file_workDirectory(&result);
 case '1': return teavm_file_isDir(NULL,0);
 case '2': return teavm_file_isFile(NULL,0);
 case '3': return teavm_file_createDirectory(NULL,0);
 }
 return 3;
}
