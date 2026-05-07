{pkgs}: {
  deps = [
    pkgs.procps
    pkgs.curl
    pkgs.wget
    pkgs.novnc
    pkgs.x11vnc
    pkgs.xorg.xinit
    pkgs.xorg.xorgserver
    pkgs.mariadb
  ];
}
