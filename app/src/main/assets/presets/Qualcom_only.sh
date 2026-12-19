#!/system/bin/sh
settings put global composition.type mdp
setprop debug.composition.type mdp
settings put global persist.sys.composition.type mdp
setprop debug.hwc.composition.type mdp
setprop debug.composition.7x27A.type mdp
setprop debug.composition.7x25A.type mdp
setprop debug.composition.8x25.type mdp
setprop debug.mdpcomp.idletime 1000
settings put global persist.hwc.mdpcomp.enable true
setprop debug.qctwa.statusbar 1
settings put global persist.sys.ssr.restart_level 1
