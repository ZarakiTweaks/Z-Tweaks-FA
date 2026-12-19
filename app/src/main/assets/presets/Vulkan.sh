#!/system/bin/sh
setprop debug.hwui.renderer skiavkthreaded
setprop debug.composition.type skiavk
setprop debug.vulkan.layers.enable 1
setprop debug.renderengine.backend skiavkthreaded
setprop debug.hwui.renderer.backend skiavkthreaded
setprop debug.rs.visual vulkan
setprop debug.hwui.shadow.renderer skiavk
setprop debug.renderengine.vulkan true
setprop debug.vulkan.layers Skia,VulkanRT,VK_LAYER_GOOGLE_threading
setprop debug.hwui.default_renderer skiavkthreaded
setprop debug.renderengine.vulkan 1
settings put global rendering_type skiavk
settings put global persist.sys.ui.rendering skiavk
