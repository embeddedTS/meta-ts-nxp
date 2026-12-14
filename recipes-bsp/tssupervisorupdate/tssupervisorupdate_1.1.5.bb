SUMMARY = "embeddedTS supervisory microcontroller update utility"
HOMEPAGE = "https://github.com/embeddedTS/tssupervisorupdate"

LICENSE = "BSD-2-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=478947041e456e00c9d226b19639b28e"

SRC_URI = "git://github.com/embeddedTS/tssupervisorupdate.git;protocol=https;nobranch=1"
# Upstream v1.1.5 tag.
SRCREV = "83444bb4e2831c697f09d5da10a9ed0db98351f7"

inherit meson
