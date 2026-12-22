#include <stdio.h>
#include <sys/stat.h>

int main(void) {
    if (mkdir("/project/generated", 0700) != 0) return 1;
    FILE *asset = fopen("/project/generated/asset.txt", "wb");
    if (!asset || fputs("WASI asset\n", asset) < 0 || fclose(asset)) return 2;
    FILE *outside = fopen("/outside-probe.txt", "wb");
    if (outside) { fclose(outside); return 3; }
    outside = fopen("/project/../outside-probe.txt", "wb");
    if (outside) { fclose(outside); return 4; }
    puts("WASI_FS_PREFLIGHT_OK");
    return 0;
}
