SUMMARY = "TS-SILO supercapacitor backup power monitor"
DESCRIPTION = "Monitor TS-SILO power events, apply charging configuration, run event hooks, and request a graceful shutdown at critical capacity."
HOMEPAGE = "https://github.com/embeddedTS/silod"

LICENSE = "MIT"
# Upstream declares its license in Cargo.toml; no separate LICENSE is present.
LIC_FILES_CHKSUM = "file://Cargo.toml;beginline=6;endline=6;md5=29c91c89ee62891477a1476375143bef"

SRC_URI = "git://github.com/embeddedTS/silod.git;protocol=https;branch=main"
SRCREV = "733605241c36662b3b02507d878430dc6b80234d"

inherit cargo cargo-update-recipe-crates systemd

require ${BPN}-crates.inc

CARGO_BUILD_FLAGS:append = " --bin silod"

# Upstream sets strip = true; let Yocto handle binary stripping.
export CARGO_PROFILE_RELEASE_STRIP = "false"

SYSTEMD_SERVICE:${PN} = "silod.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d "${D}${sbindir}"
    install -m 0755 "${B}/target/${CARGO_TARGET_SUBDIR}/silod" \
        "${D}${sbindir}/silod"

    install -d "${D}${sysconfdir}/silod"
    install -m 0644 "${S}/silo.toml.example" \
        "${D}${sysconfdir}/silod/silo.toml"

    for event in power-fail power-restored fully-charged critical; do
        install -d "${D}${sysconfdir}/silod/scripts.d/$event"
    done

    if ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
        install -d "${D}${systemd_system_unitdir}"

        # Adjust upstream's service ordering and restart behavior.
        sed -e 's|^ExecStart=.*|ExecStart=${sbindir}/silod|' "${S}/debian/service" \
            > "${D}${systemd_system_unitdir}/silod.service"

        chmod 0644 "${D}${systemd_system_unitdir}/silod.service"
    fi
}

CONFFILES:${PN} += "${sysconfdir}/silod/silo.toml"
FILES:${PN} += "${sysconfdir}/silod"
