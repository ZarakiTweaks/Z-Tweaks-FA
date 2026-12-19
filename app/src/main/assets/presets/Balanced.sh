#!/system/bin/sh
settings put global burn_in_protection 1
settings put global sys.gmaps_hack 1
settings put global vendor.user_experience 1
settings put global persist.vendor.gnss.hpLocSetUI 1
settings put global enable_freeform_support 1
settings put global lockscreen.rot_override true
settings put global sys.autobrightness_optimize true
settings put global persist.adb.notify 0
settings put global audio_safe_volume_state 0
settings put global audio.safemedia.bypass true
settings put global game_low_latency_mode 0
settings put global persist.added_boot_bgservices 3
settings put global persist.zygote.preload_threads 2
settings put global persist.sys.dalvik.multithread true
settings put global persist.sys.dalvik.hyperthreading true
settings put system multicore_packet_scheduler 1
setprop debug.cpurend.vsync false
settings put global apm_enhancement_enabled 1
settings put global persist.sys.whetstone.level 0
settings put global vendor.perf.workloadclassifier.enable true
settings put global dev.pm.dyn_samplingrate 1
settings put global persist.sys.miui_sptm.enable true
settings put global persist.miui.miperf.enable true
settings put global persist.sys.horae.enable 1
settings put global suspend.short_suspend_threshold_millis 5000
settings put global suspend.short_suspend_backoff_enabled true
settings put global zygote.critical_window.minute 4
settings put global persist.vendor.qcomsysd.enabled 0
settings put global persist.device_config.runtime_native.use_app_image_startup_cache true
settings put global persist.device_config.runtime_native_boot.pin_camera false
settings put global persist.vendor.camera.realtimethread 1
settings put global sched.colocate.enable 1
settings put global sys.config.phone_start_early true
device_config put activity_manager uses_weight true
setprop debug.OVRManager.cpuLevel 2
setprop debug.cpuprio 20
setprop debug.mtk_tflite.target_nnapi 33
setprop debug.disable_sched_boost false
setprop debug.enable.gamed 1
setprop debug.enable.hwacc 1
setprop debug.smart_scheduling 1
setprop debug.qcom.hw_haplite 1
setprop debug.qcom.hspm.enabled 1
setprop debug.syncopts 1
setprop debug.multicore.processing 1
setprop debug.use_app_native 1
setprop debug.performance.cap 100
setprop debug.performance.disturb false
setprop debug.sched.colocate.enable 1
setprop debug.singlecore.processing 0
setprop debug.threadedOpt 1
settings put system thread_priority_highest FOREGROUND
setprop debug.qualcomm.perf_coex 1
settings put global persist.sys.cpu.governor schedutil
settings put global persist.sys.gpu.governor simple_ondemand
settings put global persist.cpu.ondemand.enable 0
settings put global persist.cpu.gov.performance schedutil
settings put global vendor.skip.init 0
settings put global vendor.perf.iop_v3.enable 1
setprop debug.gpu.render.async true
settings put global uclamp_min_high_scheduling_group 25
settings put global uclamp_min_top_app 30
settings put global uclamp_min_latency_sensitive 40
settings put global cpu_gpu_render_bridge_mode 1
settings put global vendor.perf.test_avc 0
settings put global vendor.perf.bgt.enable 1
settings put system --user 0 tran_cpupower_mode 0
settings put global persist.sys.cpu_perf_mode 0
settings put global sys.init.perf_lsm_hooks 0
settings put global persist.sys.fuse.passthrough.enable true
settings put global security.perf_harden 1
settings put system mcf_continuity 0
settings put system mcf_continuity_permission_denied 1
settings put system mcf_permission_denied 1
settings put system gearhead:driving_mode_settings_enabled 0
settings put secure assistant 0
settings put secure smartspace 0
settings put global google_core_control 0
settings put global hotword_detection_enabled 0
settings put system nearby_scanning_permission_allowed 0
settings put system nearby_scanning_enabled 0
settings put system master_motion 0
settings put system motion_engine 0
settings put system air_motion_engine 0
settings put system air_motion_wake_up 0
settings put secure game_home_enable 0
settings put secure gamesdk_version 0
settings put secure game_bixby_block 1
settings put global bixby_pregranted_permissions 0
settings put system remote_control 0
settings put global master_sync_status 0
settings put global persist.service.lgospd.enable 0
settings put global persist.service.pcsync.enable 0
settings put global persist.sys.lgospd.enable 0
settings put global persist.sys.pcsync.enable 0
settings put global persist.debug.wfd.enable 0
settings put global persist.sys.wfd.virtual 0
settings put global persist.debug.sensors.hal 0
settings put global persist.sys.oiface.enable 0
settings put secure screensaver_activate_on_dock 0
settings put secure screensaver_activate_on_sleep 0
settings put secure screensaver_enabled 0
settings put system oneplus_lab_feature_key 1
settings put global verifier_verify_adb_installs 0
settings put system lab_options_visible 1
settings put global package_verifier_enable 0
pm uninstall -k --user 0 com.mobiletools.systemhelper
cmd thermalservice override-status 0
settings put secure game_auto_temperature_control 1
pm clear --user 0 com.samsung.android.game.gos
settings put system vivo_gamethermal_switch 1
setprop debug.heat_suppression 1
setprop debug.cpu.cooling.callback_freq_limit 0
setprop debug.gpu.cooling.callback_freq_limit 0
setprop debug.disable.sched.pre_cooling false
setprop debug.thermal_zone.display_hotplug_control 2
setprop debug.thermal_zone.battery_hotplug_control 2
setprop debug.thermal_zone.cpu_hotplug_control 1
setprop debug.thermal_zone.gpu_hotplug_control 1
settings put system heat_cooldown_schedule 30s
settings put system persist.vendor.disable.thermal.control 0
settings put global thermal_policy_core_lock 1
setprop debug.sqlite.wal.poolsize 4
setprop debug.sqlite.wal.syncmode NORMAL
setprop debug.sqlite.journalmode NORMAL
setprop debug.performance_schema_digests_size 0
setprop debug.strncmp.property 1
setprop debug.sqlite.syncmode NORMAL
setprop debug.sqlite.mmap_size 67108864
setprop debug.sqlite.lookaside "1200_100"
setprop debug.sqlite.journalsizelimit 1048576
setprop debug.sqlite.wal.truncatesize 1048576
setprop debug.sqlite.wal.autocheckpoint 1000
setprop debug.sqlite.busy_timeout 1250
setprop debug.sqlite.idle_connection_timeout 300000
setprop debug.sqlite.no_double_quoted_strs false
setprop debug.sqlite.close_idle_connections false
settings put global android.database.sqlite.simple_sql_comment_scanner true
settings put global android.database.sqlite.sqlite_allow_temp_tables true
settings put --user 0 global sqlite_compatibility_wal_flags legacy_compatibility_wal_enabled=false,wal_syncmode=NORMAL,truncate_size=1048576
settings put global ENFORCE_PROCESS_LIMIT false
settings put global MAX_SERVICE_INACTIVITY false
settings put global MIN_HIDDEN_APPS false
settings put global MAX_HIDDEN_APPS false
settings put global CONTENT_APP_IDLE_OFFSET false
settings put global EMPTY_APP_IDLE_OFFSET false
settings put global MAX_ACTIVITIES false
settings put global ACTIVITY_INACTIVE_RESET_TIME false
settings put global MAX_RECENT_TASKS false
settings put global MIN_RECENT_TASKS false
settings put global APP_SWITCH_DELAY_TIME false
settings put global MAX_PROCESSES false
settings put global PROC_START_TIMEOUT false
settings put global CPU_MIN_CHECK_DURATION false
settings put global GC_TIMEOUT false
settings put global SERVICE_TIMEOUT false
settings put global MIN_CRASH_INTERVAL false
settings put secure tap_duration_threshold 0.0
settings put secure touch_blocking_period 0.0
settings put system persist.vendor.qti.inputopts.enable true
settings put system persist.ts.rtmakeup true
settings put system persist.qfp.capacitive_enabled 1
settings put system tube_amp_effect 0
settings put system k2hd_effect 0
settings put global af.resampler.quality 255
settings put global persist.af.resampler.quality 255
settings put global vendor.audio.low.latency true
settings put global vendor.audio.offload.gapless.enabled true
settings put global vendor.audio.offload.multiaac.enable true
settings put global vendor.audio.offload.multiple.enabled true
settings put global vendor.audio.offload.passthrough true
settings put global vendor.audio.offload.track.enable true
settings put global vendor.audio.feature.hifi_audio.enable true
settings put global vendor.fm.a2dp.conc.disabled true
settings put global vendor.audio.spkcal.copy.inhal true
settings put system call_noise_reduction 1
settings put system call_extra_volume 1
settings put global persist.audio.fluence.mode endfire
settings put global persist.audio.hp true
settings put global vendor.audio.offload.buffer.size.kb 256
settings put global persist.vendor.audio_hal.dsp_bit_width_enforce_mode 24
settings put global persist.vendor.audio.hifi true
settings put global persist.audio.fluence.voicerec true
settings put global persist.audio.fluence.speaker false
settings put global use.voice.path.for.pcm.voip true
settings put global tunnel.audio.encode true
settings put global qc.tunnel.audio.encode true
settings put global vendor.audio.tunnel.encode true
settings put global audio.deep_buffer.media true
settings put global audio_hal.period_size 192
settings put global audio.safx.pbe.enabled false
settings put global audio.pp.asphere.enabled false
settings put global mpq.audio.decode true
settings put global vendor.audio.deep_buffer.media true
settings put global vendor.audio.feature.deepbuffer_as_primary.enable true
settings put global qc.audio.deep_buffer.media true
settings put global persist.vendor.audio.deep_buffer.media true
settings put global vendor.audio.flac.sw.decoder.24bit false
settings put global flac.sw.decoder.24bit.support false
settings put global vendor.audio.aac.sw.decoder.24bit false
settings put global vendor.audio.use.sw.alac.decoder false
settings put global vendor.audio.flac.sw.encoder.24bit false
settings put global vendor.audio.aac.sw.encoder.24bit false
settings put global vendor.audio.use.sw.ape.decoder false
settings put global use.non-omx.mp3.decoder false
settings put global use.non-omx.aac.decoder false
settings put global use.non-omx.flac.decoder false
settings put global vendor.audio.parser.ip.buffer.size 262144
settings put global vendor.mm.enable.qcom_parser 63963135
settings put global persist.audio.hifi.int_codec true
settings put global persist.vendor.audio.hifi.int_codec true
settings put global vendor.audio.matrix.limiter.enable 0
settings put global vendor.audio.capture.enforce_legacy_copp_sr false
settings put global vendor.audio.snd_card.open.retries 50
settings put global vendor.audio.volume.headset.gain.depcal true
settings put global vendor.audio.hal.output.suspend.supported true
settings put global vendor.audio.tfa9874.dsp.enabled true
settings put global persist.vendor.audio.ll_playback_bargein true
settings put global persist.vendor.audio.bcl.enabled false
settings put global persist.vendor.audio.format.24bit true
settings put global persist.vendor.audio_hal.dsp_bit_width_enforce_mode 24
settings put global persist.vendor.audio.delta.refresh true
settings put global audio.effect.a2dp.enable 1
settings put global vendor.audio.effect.a2dp.enable 1
settings put global qcom.hw.aac.encoder true
settings put global vendor.audio.hw.aac.encoder true
setprop debug.performance.accoustic.force true
setprop debug.stagefright.omx_default_rank.sw-audio 0
settings put global audio.offload.enable true
settings put global audio.offload.pcm.enable true
settings put global audio.offload.pcm.16bit.enable true
settings put global audio.offload.pcm.24bit.enable true
settings put global ble_scan_always_enabled 0
settings put global bt.max.hfpclient.connections 1
settings put global persist.bluetooth.sbc_hd_higher_bitrate 1
settings put global persist.bt.sbc_hd_enabled 1
settings put global persist.bt.enableAptXHD true
settings put global persist.service.btui.use_aptx 1
settings put global persist.vendor.bt.a2dp_offload_cap sbc-aptx-aptxtws-aptxhd-aptxadaptive-aac-ldac
settings put global persist.bluetooth.a2dp_offload.cap sbc-aptx-aptxtws-aptxhd-aptxadaptive-aac-ldac
settings put global persist.vendor.btstack.a2dp_offload_cap sbc-aptx-aptxtws-aptxhd-aptxadaptive-aac-ldac
settings put global persist.vendor.qcom.bluetooth.a2dp_offload_cap sbc-aptx-aptxtws-aptxhd-aptxadaptive-aac-ldac
settings put global persist.bluetooth.disableabsvol true
settings put global persist.vendor.btstack.enable.splita2dp true
settings put global persist.vendor.btstack.aac_frm_ctl.enabled true
settings put global persist.vendor.btstack.enable.twsplus true
settings put global persist.vendor.btstack.connect.peer_earbud true
settings put global persist.vendor.btstack.enable.twsplussho true
settings put global persist.vendor.qcom.bluetooth.aac_frm_ctl.enabled true
settings put global persist.vendor.qcom.bluetooth.twsp_state.enabled false
settings put global persist.vendor.qcom.bluetooth.enable.splita2dp true
settings put global persist.bt.a2dp.aptx_disable false
settings put global persist.bt.a2dp.aptx_hd_disable false
settings put global persist.bt.a2dp.aac_disable false
settings put global persist.vendor.btstack.enable.lpa false
settings put global persist.vendor.bt.a2dp.aac_whitelist false
settings put global persist.vendor.bt.aac_frm_ctl.enabled true
settings put global persist.vendor.bt.aac_vbr_frm_ctl.enabled true
settings put global persist.vendor.qcom.bluetooth.scram.enabled false
settings put global persist.vendor.qcom.bluetooth.aac_frm_ctl.enabled true
settings put global persist.vendor.qcom.bluetooth.aac_vbr_ctl.enabled true
settings put global persist.vendor.qcom.bluetooth.twsp_state.enabled false
settings put global vendor.fm.a2dp.conc.disabled true
settings put global shutdown.mode hibernate
settings put global warmboot.capability 1
setprop debug.hwui.profile false
setprop debug.hwui.webview_overlays_enabled true
settings put global sys.use_fifo_ui 0
settings put global persist.sys.cpu.renderthreads 3
setprop debug.hwui.render_thread true
settings put global persist.sys.disable_skia_path_ops false
setprop debug.skia.max_memory_usage_mb 768
setprop debug.hwui.drop_shadow_cache_size 40
setprop debug.hwui.texture_cache_size 200
setprop debug.hwui.gradient_cache_size 32
setprop debug.hwui.path_cache_size 32
setprop debug.hwui.shape_cache_size 20
setprop debug.hwui.layer_cache_size 64
setprop debug.hwui.enable_f16 true
setprop debug.hwui.enable_partial_updates true
setprop debug.skia.threaded_mode true
setprop debug.hwui.render_thread_count 3
setprop debug.skia.num_render_threads 3
setprop debug.skia.render_thread_priority -1
settings put global persist.sys.gpu.working_thread_priority -1
setprop debug.rs.shader SPIR-V
settings put global rs.gpu.renderscript 0
settings put global enable_gpu_renderer true
setprop debug.hwui.target_cpu_time_percent 80
setprop debug.hwui.target_gpu_time_percent 75
setprop debug.enable_scissor_optimization true
setprop debug.hwui.disable_scissor_opt false
setprop debug.hwui.shadow.renderer monolithic
settings put global hwui.use_gpu_pixel_buffers true
setprop debug.hwui.use_gpu_pixel_buffers true
settings put global hwui.text_gamma_correction lookup
settings put global hwui.use.blacklist true
settings put global hwui.render_dirty_regions true
setprop debug.hwui.render_dirty_regions true
setprop debug.hwui.show_dirty_regions false
settings put global DEBUG_DIRTY_REGION false
settings put global use_egl_mode 1
settings put global sys.egl.enable_frame_preload false
setprop debug.egl.buffcount 3
setprop debug.egl.swapinterval 1
settings put global vendor.debug.egl.swapinterval 1
settings put global persist.sys.egl.swapinterval 1
setprop debug.gl.swapinterval 1
setprop debug.egl.force_msaa false
setprop debug.egl.force_fxaa false
setprop debug.egl.force_smaa false
setprop debug.egl.force_ssaa false
setprop debug.egl.force_taa false
setprop debug.egl.force_txaa false
setprop debug.egl.force_csaa false
setprop debug.egl.msaa 0
setprop debug.hwui.msaa_sample_count 0
setprop debug.vulkan.enable_msaa false
setprop debug.hwui.disable_msaa true
settings put global persist.sys.force_msaa 0
settings put global hw3d.force.msaa 0
settings put global persist.sys.force_no_aa 1
setprop debug.sf.disable_antialiasing 1
settings put global persist.debug.force_disable_msaa 1
setprop debug.enable.sglscale 1
settings put global persist.hwc.ptor.enable true
setprop debug.gr.swapinterval 1
settings put global vendor.debug.gr.swapinterval 1
settings put global persist.sys.debug.gr.swapinterval 1
setprop debug.gr.numframebuffers 3
settings put global composition.type asn
setprop debug.composition.type asn
setprop debug.hwc.composition.type asn
settings put global persist.sys.composition.type asn
setprop debug.mediatek.composition.type asn
setprop debug.gralloc.gfx_ubwc_disable 0
setprop debug.gralloc.enable_fb_ubwc 1
settings put global vendor.gralloc.enable_fb_ubwc 1
settings put global vendor.gralloc.disable_wb_ubwc 0
setprop debug.hwui.skip_empty_damage true
setprop debug.hwui.use_buffer_age true
setprop debug.hwui.use_partial_updates true
setprop debug.hwui.use_hint_manager true
setprop debug.hwui.clip_surfaceviews true
setprop debug.hwui.disable_draw_defer false
setprop debug.hwui.disable_draw_reorder false
setprop debug.hwui.app_memory_policy true
settings put global persist.sys.perf.topAppRenderThreadBoost.enable true
setprop debug.hwui.filter_test_overhead false
setprop debug.hwui.overdraw false
settings put global hwui.texture_cache_flushrate 0.35
settings put global texture_atlas_cache_override 0.30
settings put global texture_atlas_cache_entry_override 0.04
settings put global texture_atlas_map_pool_override 0.18
settings put global buffer_size 1.0
setprop debug.hwui.disable_zrle 0
settings put global sf.ddms 0
setprop debug.sf.enable 1
setprop debug.sf.gpuoverlay 1
setprop debug.sf.layer_smoothness 0
setprop debug.sf.layer_timeout 8
setprop debug.sf.early_phase_limit 8
setprop debug.sf.viewmotion 0
setprop debug.sf.swapinterval 1
setprop debug.sf.enable_egl_backpressure 1
setprop debug.sf.enable_hgl 0
setprop debug.sf.max_igbp_list_size 16
setprop debug.sf.max_igbp_buffers 16
setprop debug.sf.sa_enable 1
setprop debug.sf.lag_adj 0
setprop debug.sf.showupdates 0
setprop debug.sf.showcpu 0
setprop debug.sf.showbackground 0
setprop debug.sf.showfps 0
setprop debug.sf.showentropy 0
setprop debug.sf.showgpu 0
setprop debug.sf.showopengl 0
setprop debug.sf.showram 0
setprop debug.sf.showswap 0
setprop debug.sf.showthermal 0
setprop debug.sf.showvulkan 0
setprop debug.sf.showzram 0
setprop debug.sf.showtouchscreen 0
setprop debug.sf.gpu_comp_tiling 1
setprop debug.sf.recomputecrop 0
setprop debug.sf.gpu_freq_index 4
setprop debug.sf.gpu_freq_indeks 4
setprop debug.sf.hwc.canUseABC 1
setprop debug.sf.enable_small_dirty_detection true
setprop debug.sf.send_late_power_session_hint true
setprop debug.sf.send_early_power_session_hint true
setprop debug.surface_flinger.protected_contents false
setprop debug.sf.enable_layer_caching true
setprop debug.sf.enable_gl_backpressure 1
setprop debug.sf.perf_fps_early_gl_phase_offset_ns 5000000
setprop debug.surface_flinger.vsync_event_phase_offset_ns 1500000
setprop debug.surface_flinger.vsync_sf_event_phase_offset_ns 1500000
setprop debug.sf.early_app_phase_offset_ns 250000
setprop debug.sf.early_gl_app_phase_offset_ns 7500000
setprop debug.sf.early_gl_phase_offset_ns 1500000
setprop debug.sf.early_phase_offset_ns 250000
setprop debug.sf.high_fps_early_gl_phase_offset_ns 6500000
setprop debug.sf.high_fps_early_phase_offset_ns 6100000
setprop debug.sf.high_fps_late_app_phase_offset_ns 1000000
setprop debug.sf.phase_offset_threshold_for_next_vsync_ns 6000000
setprop debug.sf.early.app.duration 7500000
setprop debug.sf.early.sf.duration 4000000
setprop debug.sf.earlyGl.app.duration 7500000
setprop debug.sf.earlyGl.sf.duration 5000000
setprop debug.sf.late.app.duration 8333333
setprop debug.sf.late.sf.duration 6000000
setprop debug.sf.hwc.min.duration 2000000
setprop debug.sf.region_sampling_timer_timeout_ns 200000000
setprop debug.sf.region_sampling_period_ns 200000000
setprop debug.renderengine.frame_interval_ns 8333333
setprop debug.hwui.frame_time_budget_ns 8333333
settings put global present_time_offset_from_vsync_ns 500000
setprop debug.sf.present_time_offset_ns 500000
setprop debug.sf.disable_backpressure 0
setprop debug.sf.enable_advanced_sf_phase_offset 0
setprop debug.sf.use_phase_offsets_as_durations 1
setprop debug.sf.disable_client_composition_cache 0
setprop debug.sf.treat_170m_as_sRGB 0
setprop debug.sf.latch_unsignaled 0
setprop debug.sf.auto_latch_unsignaled true
setprop debug.sf.enable_planner_prediction false
setprop debug.sf.hwc_hotplug_error_via_neg_vsync 0
setprop debug.sf.hwc_hdcp_via_neg_vsync 0
setprop debug.sf.layer_caching_active_layer_timeout_ms 1000
setprop debug.sf.predict_hwc_composition_strategy 0
settings put global persist.sys.sf.native_mode 1
device_config put surface_flinger_native_boot max_frame_buffer_acquired_buffers 3
settings put global viewroot.profile_rendering false
settings put global persist.sys.miui_animator_sched.sched_threads 10
settings put global persist.vendor.display.miui.composer_boost 2-5
settings put global persist.sys.miui_animator_sched.bigcores 2-5
settings put global persist.sys.miui.sf_cores 2-6
settings put global persist.sys.force_sw_gles 0
settings put global persist.sys.force_sw_vulkan 0
settings put global sdm.debug.disable_scalar 0
settings put global sdm.debug.disable_inline_rotator 0
settings put global sdm.debug.disable_inline_rotator_secure 0
settings put global sdm.debug.prefersplit 0
settings put global sdm.debug.disable_dest_sc 0
settings put global sdm.debug.disable_p 0
settings put global Partial_split 0
setprop debug.hwui.enable_bp_cache true
settings put global vendor.iop.enable_uxe 0
settings put global running_without_sync_framework false
setprop debug.rs.max-threads 3
setprop debug.hwui.force_flush_of_tiles 0
setprop debug.hwui.force_gpu_filter_bicubic 0
setprop debug.hwui.render_priority -1
setprop debug.hwui.use_renderscript 0
setprop debug.mdpcomp.maxpermixer 4
settings put global persist.hwc.mdpcomp.maxpermixer 4
setprop debug.mdpcomp.maxlayer 3
setprop debug.egl.native_scaling true
setprop debug.hwui.render_dirty_region_size 1
setprop debug.hwui.composition 1
setprop debug.hwui.force_gpu_render 0
setprop debug.oculus.gpuLevel 2
setprop debug.OVRManager.gpuLevel 2
setprop debug.mdp.ctl.enable_a_llcc true
setprop debug.enable-force-gpu-rendering false
setprop debug.disable.hwacc 0
setprop debug.mediatek.appgamepq_compress 1
setprop debug.mediatek.disp_decompress 1
setprop debug.disable_client_composition_cache 0
setprop debug.forceAutoTextureCompression 1
setprop debug.hwc.dynThreshold 3.5
setprop debug.hwc.dynThresholdYuv 2.0
setprop debug.gles.layers EGL_KHR_gl_texture_cubemap_image,EGL_KHR_gl_texture_3D_image,EGL_KHR_gl_renderbuffer_image
setprop debug.hwc.swapchain 1
setprop debug.hwc.debug_composition_cache 0
setprop debug.hwui.disable_gpu_cache false
setprop debug.gralloc.map_fb_memory 0
settings put global vendor.gralloc.map_fb_memory 0
setprop debug.hal_client_domain default
setprop debug.hwc.bq_count 3
setprop debug.hwc.compose_level 0
setprop debug.hwui.force_gpu_for_2d 0
setprop debug.hwc.disabletonemapping false
setprop debug.hwc.mdpThreshold 5.0
setprop debug.hwui.renderscript 0
setprop debug.hwui.force_cpu_layers 0
setprop debug.hwui.use_small_cache 0
setprop debug.hwc.nodirtyregion 0
setprop debug.hwc.force_gpu 0
setprop debug.hwc.winupdate 1
setprop debug.hwui.use_d2d 1
setprop debug.hwui.use_d2d_for_layer_draws 1
setprop debug.hwui.use_gl_surface_for_screenshots 0
setprop debug.mdpcomp.4k2kSplit 1
setprop debug.qsg_renderer qsggl
setprop debug.renderer.process 1
setprop debug.renderer.process_compound 1
setprop debug.renderthread.reduceopstasksplitting true
settings put global renderthread.skia.reduceopstasksplitting true
setprop debug.rs.default-CPU-buffer 32768
setprop debug.rs.forcecompat 0
setprop debug.scenegraph.batching_performance 1
setprop debug.sdm.support_writeback 1
setprop debug.gpu.texture_cache_size 96
settings put global render_shadows_in_compositor false
settings put global hardware_accelerated_rendering_enabled 1
settings put global gpu_renderer 1
settings put global persist.sys.gpu.rendering true
settings put global gpu_texture_cache_size 96
settings put global hardware_accelerated_graphics_decoding 1
settings put global gpu_mode 1
settings put global gpu.memory_limit 128
settings put global gpu.compute_mode multi
settings put global render.enable_gpu_scaling false
setprop debug.fps.divisor 1
setprop debug.hwui.renderer.batch true
settings put global vendor.display.disable_excl_rect_partial_fb 0
settings put global vendor.display.enable_posted_start_dyn 1
settings put global persist.sys.force_highendgfx false
settings put global sys.hwc.mdp_downscale_enable true
setprop debug.renderengine.present_thread_priority normal
setprop debug.hwui.renderer_mode graphite
setprop debug.sf.pipeline_composition_mode dynamic
settings put global anim_frame_skip 0
settings put global launcher_transition_skip 0
settings put system wallpaper_display_optimization 1
settings put global enable_render_thread_opt 1
settings put global enable_render_cache_priority 1
settings put global disable_ui_block_watchdog 1
settings put global dynamic_render_task_control 1
settings put global pre_render_pipeline_optimization 1
settings put global enable_sysui_prewarm_cache 1
settings put global hardware_draw_thread_priority_boost 1
settings put global render_frame_batch_optimize 1
settings put global ui_draw_batch_priority_boost 0
setprop debug.gralloc.disable_ahardware_buffer 0
setprop debug.ui.default_mapper 4
setprop debug.ui.default_gralloc 4
setprop debug.renderengine.graphite true
setprop debug.hwui.shadow_renderer graphite
setprop debug.hwui.drawing_enabled true
setprop debug.threadedOpt 1
setprop debug.sf.set_binder_thread_rt 0
setprop debug.sf.multithreaded_present 1
setprop debug.hwui.render_ahead false
setprop debug.sf.draw_policy defer
setprop debug.gfx.driver 1
settings put global persist.sys.rendercomposer.enable true
settings put global persist.sys.ui.rendering 1
settings put global persist.sys.downscale.disable false
setprop debug.hwui.anim_pipeline deferred
setprop debug.skia.enable_reuse_scratch_textures 1
setprop debug.renderengine.blur_algorithm false
setprop debug.renderengine.capture_filename ''
setprop debug.renderengine.restore_blur_step false
setprop debug.renderengine.graphite_preview_optin true
setprop debug.sf.hwc_service_name drmfb
setprop debug.sf.enable_hwc_vds 0
settings put global persist.sys.rendercomposer.enable true
setprop debug.hwui.anim_pipeline adaptive
setprop debug.sf.draw_policy adaptive
setprop debug.sf.pipeline_composition_mode adaptive
setprop debug.gpu.composition_optimization_mode adaptive
setprop debug.hwui.render_throttle 1
setprop debug.sf.flush_behavior_immediate 0
settings put global persist.sys.surface_throttling_bypass 0
settings put global persist.gpu.pipeline_bypass_limiter false
settings put global enable_app_draw_immediate 0
settings put global wallpaper_display_optimization 1
settings put global wallpaper_render_priority 0
settings put global compositor_jank_ignore true
settings put global render_engine_retries 0
settings put global vsync_skew_control 0
settings put global display_vsync_smoothness_boost 0
settings put global dynamic_render_task_control 1
settings put global dynamic_thread_priority_control 1
settings put global fast_jank_recovery 0
settings put global enforce_render_path_consistency 0
settings put global frame_jank_detector_disable 1
settings put global render_pipeline_injection_override 0
settings put global frame_buffer_flush_disable 1
settings put global frame_dispatch_engine_mode shared
settings put global render_queue_policy adaptive
settings put global gpu_thread_frame_persist 0
settings put global ui_surface_render_frame_push 0
settings put global surfaceflinger_composition_mode overlay
settings put global frame_rate_protection_disable 0
settings put global animation_frame_hold_force 0
settings put global hwui_frame_defer_disable 0
settings put global buffer_hold_full_render 0
settings put global render_thread_draw_queue_extend 0
settings put global input_frame_sync_resolution normal
settings put global system_frame_policy_persisted 0
settings put global com.android.graphics.surfaceflinger.flags.graphite_renderengine true
settings put global com.android.graphics.surfaceflinger.flags.multithreaded_present true
settings put global com.android.graphics.surfaceflinger.flags.enable_layer_command_batching true
settings put global hardware_accelerated true
settings put global vendor.display.use_layer_ext 1
settings put global persist.vendor.vcb.ability true
settings put global persist.vendor.vcb.enable true
settings put global persist.sys.cabc.enable 1
settings put global sdm.debug.disable_skip_validate 0
settings put global persist.sys.use_dithering 0
settings put global persist.qfp.wup_display 1
setprop debug.surface_flinger.enable_sdr_dimming 1
setprop debug.display.cabc.level 3
setprop debug.hwui.disabledither true
setprop debug.hwc.force_gpu_reset_on_hotplug false
setprop debug.hwc.force_gpu_reset_on_change false
setprop debug.hwc.force_gpu_reset_on_vsync false
setprop debug.sf.enable_adpf_cpu_hint true
settings put global android.os.adpf_use_fmq_channel true
settings put global android.os.adpf_use_fmq_channel_fixed true
settings put global android.os.adpf_fmq_eager_send true
settings put global android.os.adpf_hwui_gpu true
settings put global android.os.adpf_prefer_power_efficiency true
settings put global doze.display.supported true
settings put global doze.pulse.notifications false
settings put global doze.use.accelerometer 0
settings put global doze.pickup.vibration.threshold 2000
settings put global doze.pulse.brightness 5
settings put global doze.pulse.delay.in 200
settings put global doze.pulse.duration.in 1000
settings put global doze.pulse.duration.out 1000
settings put global doze.pulse.duration.visible 3000
settings put global doze.pulse.proxcheck 0
settings put global doze.pulse.schedule 300s,900s,1800s
settings put global doze.pulse.schedule.resets 3
settings put global doze.pulse.sigmotion 0
settings put global doze.shake.acc.threshold 10
settings put global doze.vibrate.sigmotion 0
setprop debug.doze.component 0
settings put global debug.sf.refresh 120
settings put global sys.display-refresh 120
settings put global persist.sys.display.refresh 120
setprop debug.surface_flinger.enable_frame_rate_override 120
setprop debug.hwui.frame_rate 120
setprop debug.fps.max 120
setprop debug.hwui.profile.maxframes 120
setprop debug.OVRPlugin.systemDisplayFrequency 120
setprop debug.display.peak_refresh_rate 120
setprop debug.sf.fps 120
setprop debug.sf.scroll_boost_refreshrate 120
setprop debug.hwui.fps 120
setprop debug.refresh_rate.view_override 120.0
setprop debug.hwc.max_fps 120
setprop debug.javafx.animation.frame 120.0
setprop debug.sf.max_frame_rate 120
setprop debug.javafx.animation.framerate 120.0
setprop debug.oculus.refreshRate 120.0
setprop debug.redroid.fps 120.0
setprop debug.sf.frame_rate_multiple_threshold 90
settings put global max_refresh_rate 120.0
settings put global user_refresh_rate 120.0
settings put global peak_refresh_rate 120.0
settings put global max_frame_rate 120
settings put global default_refresh_rate 120
settings put global adaptive_refresh_rate 120
settings put global render.max_fps 120
settings put global cpu.fps auto
settings put global gpu.fps auto
settings put global vendor.display.enable_optimize_refresh 1
setprop debug.hwui.fps_divisor 1
settings put global persist.vendor.dfps.level 1
settings put global persist.vendor.power.dfps.level 1
setprop debug.sf.use_frame_rate_priority 1
settings put system surface_flinger_use_frame_rate_api true
settings put global persist.metadata_dynfps.disable 0
settings put global vendor.perf.framepacing.enable true
settings put global persist.sys.framepredict.enable false
settings put global persist.sys.fps.constant 0
setprop debug.display.render_frame_rate_is_physical_refresh_rate true
settings put global persist.sys.oem_smooth 0
settings put global debug.hwc.asyncdisp 0
settings put global persist.sys.surfaceflinger.idle_reduce_framerate_enable true
settings put global vendor.boostfwk.transsion.frameprefetcher 0
setprop debug.sf.set_idle_timer_ms 1000
setprop debug.composition.sync_mode 0
setprop debug.hwui.fb_size_percent 100
setprop debug.hwui.dyn_fps 1
setprop debug.frame.pacing 1
setprop debug.sf_frame_rate_multiple_fences 0
setprop debug.surface_flinger.refresh_rate_switching 1
setprop debug.hwui.frame_time_limit 8
setprop debug.javafx.animation.fullspeed true
setprop debug.performance.force_fps 0
setprop debug.sf.min-frame_rate_multiple_threshold 1
setprop debug.renderengine.vsync_enforce_mode relaxed
setprop debug.fps.governor relaxed
setprop debug.hwc.asyncdisetprop 0
setprop debug.sf.vsync.native 1
setprop debug.hwc.fakevsync 0
setprop debug.sf.recompute_visible_regions 0
setprop debug.sf.enable_advanced_dithering 1
setprop debug.sf.predict_composition_strategy 0
setprop debug.hwui.jank_threshold 100
setprop debug.hwui.enable_buffer_queue_pacing 1
settings put global persist.sys.smartfps 1
settings put global persist.sys.autofps.mode 1
settings put global persist.sys.fpsctrl.enable 1
settings put global persist.sys.dynamic_fps.enable 1
settings put global default_fps_override 0
settings put global enable_frame_pacing true
settings put global persist.sys.vsync.controller_mode relaxed
settings put global disable_vsync_fallback true
settings put global max_render_ahead_frames 0
settings put global refresh_rate_switching_type 1
settings put global frame_drop_guard 0
settings put global display_render_ahead_limit 0
settings put global bypass_framerate_scaling 0
settings put global draw_pipeline_resync_frame 1
settings put global ui_scroll_frame_queue_optimize 1
settings put global scroll_rasterizer_latency_optimize 1
settings put global vendor.display.enable_async_powermode 0
settings put global vendor.display.use_smooth_motion 0
settings put global persist.sys.dynamic_fps_scaling 1
settings put global persist.sys.auto_refresh_downscale 1
settings put global frame_render_smoothness_enhancer 0
settings put global vsync_phase_adjust 0
settings put global frame_buffer_drop_fix 0
settings put global enable_global_frame_scheduler 0
settings put global enforce_frame_coherence 0
settings put global ui_render_skip_limit 0
settings put global bypass_framerate_scaling 0
settings put global stable_framerate_mode 0
settings put global media.stagefright.enable-player true
settings put global media.stagefright.enable-meta true
settings put global media.stagefright.enable-scan true
settings put global media.stagefright.enable-http true
settings put global media.stagefright.enable-rtsp true
settings put global media.stagefright.enable-record true
settings put global media.stagefright.enable-aac true
settings put global media.stagefright.enable-fma2dp true
settings put global media.stagefright.enable-qcp true
settings put global vidc.debug.perf.mode 2
settings put global mmp.enable.3g2 true
settings put global media.aac_51_output_enabled true
settings put global mm.enable.smoothstreaming true
settings put global mm.disable.sec_smoothstreaming false
settings put global mm.enable.sec.smoothstreaming true
settings put global mm.enable.qcom_parser 13631487
settings put global av.debug.disable.pers.cache false
settings put global vendor.vidc.enc.disable_bframes 1
settings put global video.disable.ubwc 0
settings put global vidc.enc.dcvs.extra-buff-count 2
settings put global media.swhevccodectype 0
settings put global media.hwhevccodectype 0
settings put global media.stagefright.audio.deep true
settings put global persist.sys.media.use-awesome 0
settings put global encoder.video.profile high
settings put global mm.mpeg4dp.hw.support true
settings put global vidc.dec.120fps.enabled 1
settings put global vidc.dec.drc.enable 1
setprop debug.config.media.video.ais.support true
setprop debug.config.media.video.frc.support true
setprop debug.media.video.frc true
setprop debug.media.video.vpp false
setprop debug.stagefright.ccodec 4
setprop debug.stagefright.omx_default_rank 256
setprop debug.media.codec2 2
setprop debug.stagefright.c2inputsurface -1
settings put global render.enable_gpu_decoding true
settings put global hardware_accelerated_video_decode 1
settings put global hardware_accelerated_video_encode 1
settings put global cache.clean 0
settings put global fstrim_mandatory_interval 259200000
settings put global persist.sys.scrollingcache 1
settings put global scrollingcache 1
settings put global persist.sys.purgeable_assets 1
setprop debug.qctwa.preservebuf 1
settings put global app_standby_enabled 1
settings put global persist.sys.spc.screenoff_kill_enable false
setprop debug.kill_allocating_task 0
settings put global always_finish_activities 0
settings put global force_background_check false
settings put global forced_app_standby_for_small_battery_enabled true
settings put global service.zram 0
settings put global zram.default 0
settings put global zram 0
settings put global zram_enabled 0
settings put global ram_expand_size 0
settings put global sys.usap.enable false
settings put global persist.sys.usap_pool_enabled true
settings put global persist.device_config.runtime_native.usap_pool_enabled true
settings put global persist.device_config.runtime_native.usap_pool_refill_delay_ms 3000
settings put global persist.device_config.runtime_native.usap_pool_size_max 10
settings put global persist.device_config.runtime_native.usap_pool_size_min 1
settings put global persist.device_config.runtime_native.usap_refill_threshold 5
settings put global usap_prefer_idle true
settings put global usap_priority_boost false
settings put global usap_aggressive_refill false
settings put global usap_refill_threshold 0
settings put global usap_pool_refill_delay_ms 500
settings put global usap_pool_size_min 2
settings put global usap_pool_size_max 4
device_config put activity_manager use_compaction true
settings put global vendor.power.pasr.enabled false
settings put global vendor.pasr.activemode.enabled false
settings put global arm64.memtag.process.system_server off
settings put global persist.arm64.memtag.system_server off
settings put global settings_enable_monitor_phantom_procs true
device_config put activity_manager max_phantom_processes 64
settings put global boot_time_max_phantom_processes 64
settings put global persist.vendor.sys.memplus.enable false
settings put global persist.sys.minfree_6g 16384,20480,32768,131072,230400,286720
settings put global persist.sys.minfree_8g 16384,20480,32768,131072,384000,524288
settings put global persist.sys.minfree_12g 16384,20480,131072,384000,524288,819200
settings put global persist.sys.minfree_def 16384,20480,32768,131072,230400,286720
settings put global persist.sys.gz.enable true
settings put global persist.sys.spc.enabled true
settings put global persist.sys.spc.extra_free_enable false
settings put global lmk.autocalc true
settings put global vendor.perf.iop_v3.enable 0
settings put global persist.sys.autoclearsave 0
settings put global config.disable_atlas false
device_config put activity_manager use_oom_re_ranking true
device_config put activity_manager proactive_kills_enabled false
device_config put runtime_native_boot enable_generational_cc true
device_config put runtime_native_boot is_uffd_gc_enabled true
settings put global enable_uffd_gc_2 true
settings put global offload_queue_enabled true
device_config put runtime_native_boot enable_readahead false
settings put global iorap_readahead_enable false
settings put global iop.enable_prefetch_ofr 0
settings put global iorapd.perfetto.enable false
settings put global persist.device_config.runtime_native_boot.iorap_readahead_enable false
setprop debug.c2.use_dmabufheaps 1
setprop debug.ioprio 5
settings put global native_heap_zero_init 0
settings put global native_memtag_sync 0
settings put global sys.config.spcm_enable false
settings put global sys.config.spcm_kill_skip true
settings put global sys.config.samp_spcm_enable false
settings put global sys.config.spcm_db_enable false
settings put global sys.config.spcm_db_launcher false
settings put global sys.config.spcm_preload_enable false
settings put global sys.config.spcm_gcm_kill_enable false
settings put global cgroup_disable memory
settings put global vendor.enable.prefetch 0
settings put global vendor.iop.enable_prefetch_ofr 0
settings put global persist.preload.common 0
settings put global activity_starts_logging_enabled 0
setprop debug.atrace.tags.enableflags false
settings put secure send_action_app_error 0
settings put system send_security_reports 0
settings put global logcat.live disable
settings put global logcast.live disable
settings put global live.logcat disable
setprop debug.logcat.enable false
settings put global persist.sys.offlinelog.logcatkernel false
settings put global persist.sys.offlinelog.logcat 0
settings put global persist.sys.offlinelog.kernel 0
settings put global persist.android.strictmode 0
settings put global persist.log.tag 0
settings put global persist.log.tag.snet_event_log 0
setprop debug.generate-debug-info false
settings put global debug.enabletr false
settings put global persist.wpa_supplicant.debug false
settings put global vendor.audio.dump.elevoc false
settings put global media.metrics.enabled 0
settings put global media.metrics 0
settings put global vidc.debug.level 0
settings put global media.stagefright.log-uri 0
settings put global vendor.vidc.debug.level 0
setprop debug.sf.log_expensive_rendering 0
setprop debug.overlayui.enable 0
setprop debug.egl.prifiler 0
setprop debug.systemui.latency_tracking 0
setprop debug.qsg.renderer 0
setprop debug.renderengine.capture_skia_ms 0
setprop debug.hwui.initialize_gl_always true
setprop debug.hwui.skip_eglmanager_telemetry true
setprop debug.hwui.show_layer_grid 0
setprop debug.hwui.show_layer_bounds 0
setprop debug.hwui.show_draw_order 0
setprop debug.hwui.show_draw_calls 0
setprop debug.hwui.profile.maxframes 0
setprop debug.hwui.skp_filename false
setprop debug.hwui.show_non_rect_clip hide
setprop debug.hwui.skia_use_perfetto_track_events false
setprop debug.hwui.skia_tracing_enabled false
setprop debug.hwui.capture_skp_enabled false
setprop debug.hwui.trace_gpu_resources false
setprop debug.hwui.show_layers_updates false
setprop debug.hwui.level 0
setprop debug.hwui.skia_atrace_enabled 0
setprop debug.hwc.otf 0
setprop debug.hwc_dump_en 0
setprop debug.egl.traceGpuCompletion false
setprop debug.mdpcomp.logs 0
setprop debug.gpu.debug_layers_on 0
setprop debug.egl.traceGpuCompletion false
setprop debug.egl.profiler 0
setprop debug.enable.wl_log 0
setprop debug.hwc_dump_en 0
setprop debug.sf.dump 0
setprop debug.sf.ddms 0
setprop debug.sf.gpuoverlay 0
setprop debug.sf.sa_log 0
setprop debug.sf.enable_transaction_tracing false
setprop debug.sf.nativedump false
settings put global sf.debug.enable3D 0
settings put global sf.debug.enable2D 0
settings put global persist.debug.sf.enable_layer_lifecycle_manager false
settings put global persist.sys.use_gpu_fps_counter 0
settings put global frame_skip_debug 0
setprop debug.gpu.mode 0
setprop debug.hwui.use_dvfs 0
setprop debug.rs.debug 0
setprop debug.rs.rsov 0
setprop debug.rs.profile 0
setprop debug.rs.script 0
setprop debug.rs.shader 0
setprop debug.rs.shader.attributes 0
setprop debug.rs.shader.uniforms 0
setprop debug.rs.visual 0
setprop debug.rs.reduce 0
setprop debug.rs.reduce-split-accum 0
setprop debug.egl.log_config 0
setprop debug.sf.enable_egl_image_tracker 0
setprop debug.show_refresh_rate_overlay_spinner 0
setprop debug.egl.callstack 0
setprop debug.choreographer.callback 0
setprop debug.hwc.logvsync 0
setprop debug.disable_FragmentIndex true
setprop debug.egl.traceGpuCompletion 0
setprop debug.hwc.showfps 0
setprop debug.hwc.debug_level 0
setprop debug.hwc.debug_view 0
setprop debug.hwc.debug_overlay 0
setprop debug.hwui.capture_skp_frames 0
setprop debug.hwui.layer 0
setprop debug.hwui.layer_stats 0
setprop debug.hwui.show_fps 0
setprop debug.hwui.show_phases 0
setprop debug.hwui.show_timings 0
setprop debug.hwui.profiler 0
setprop debug.hwui.show_draw_order 0
setprop debug.hwui.show_perfetto 0
setprop debug.hwui.show_draw_calls 0
setprop debug.hwui.perfetto_profile_mode none
setprop debug.hwui.show_render_thread_time 0
setprop debug.hwui.show_layer_grid 0
setprop debug.hwui.show_layer_bounds 0
setprop debug.hwui.overdraw false
setprop debug.hwui.trace 0
setprop debug.hwui.force_gpu_for_layer_tests 0
setprop debug.perfhudes 1
setprop debug.hwui.use_gl_trace 0
settings put global gpu_debug_layers 0
setprop debug.hwc.logvsync 0
settings put global assist_launch_event_logging_enabled 0
settings put global frame_skip_debug 0
settings put global interaction_jank_monitor_enabled false
settings put global interaction_jank_monitor_debug_overlay_enabled false
setprop debug.performance_schema_max_memory_classes 0
settings put global sys.games.gt.prof 0
settings put global debugtool.anrhistory 0
settings put global profiler.debugmonitor false
settings put global profiler.launch false
settings put global profiler.hung.dumpdobugreport false
settings put global profiler.force_disable_err_rpt 1
settings put global profiler.force_disable_ulog true
settings put global profiler.force_disable_err_rpt true
settings put global persist.sampling_profiler 0
settings put system rakuten_denwa 0
settings put global persist.service.pcsync.enable 0
settings put global persist.service.lgospd.enable 0
settings put global persist.vendor.verbose_logging_enabled false
settings put global persist.traced.enable 0
settings put global persist.camera.mct.debug 0
settings put global persist.camera.iface.logs 0
settings put global persist.camera.imglib.logs 0
settings put global persist.camera.isp.debug 0
settings put global persist.camera.sensor.debug 0
settings put global persist.camera.debug.logfile 0
settings put global persist.sys.fw.camera.status 0
settings put global persist.camera.stats.test 0
settings put global vendor.persist.camera.stats.test 0
settings put global camera.debug.logfile 0
settings put global persist.sys.strictmode.disable true
settings put global persist.vendor.radio.adb_log_on 0
settings put global persist.vendor.sys.modem.logging.enable false
settings put global sys.wifitracing.started 0
settings put global logd.statistics 0
settings put global logd.logpersistd.enable false
settings put global logd.kernel false
settings put global persist.logd.size OFF
settings put global persist.logd.size.radio OFF
settings put global persist.logd.size.system OFF
settings put global logd.ready false
settings put global logd.logpersistd.enable 0
settings put global persist.logd.logpersistd 0
settings put global logd.statistics 0
settings put global persist.sys.qlogd 0
settings put global persist.sys.qc.sub.rdump.on 0
settings put global libc.debug.malloc 0
settings put global debug_test 0
settings put global net.ipv4.tcp_no_metrics_save 1
settings put global net.ipv6.tcp_no_metrics_save 1
settings put global persist.vendor.wifienhancelog 0
settings put global persist.sys.wifi_track false
settings put global netstats_store_files_in_apexdata false
settings put global netstats_import_legacy_target_attempts 0
settings put global persist.ims.disableADBLogs 1
settings put global persist.ims.disableDebugLogs 1
settings put global persist.ims.disableQXDMLogs 0
settings put global persist.ims.disableIMSLogs 0
settings put global persist.ims.enableADBLogs 0
settings put global persist.ims.enableDebugLogs 0
settings put global persist.data.qmi.adb_logmask 0
settings put global persist.oem.dump 0
settings put global sys.games.gt.prof 0
settings put global sys.miui.ndcd off
settings put global persist.sys.perf.debug false
settings put global sys.lmk.reportkills false
settings put global persist.sys.lmk.reportkills false
settings put global persist.traced_perf.enable 0
settings put global persist.device_config.runtime_native_boot.iorapd.perfetto.enable false
settings put global config.disable_rtt true
setprop debug.qualcomm.sns.hal 0
setprop debug.qualcomm.sns.daemon 0
setprop debug.qualcomm.sns.libsensor1 0
settings put global persist.data.qmi.adb_logmask 0
settings put global persist.brcm.log none
settings put global persist.brcm.cp_crash none
settings put global persist.brcm.ap_crash none
setprop debug.enable.wl_log 0
settings put global rw.logger 0
settings put global persist.debug.sensors.hal 0
settings put global persist.service.logging.disable true
settings put global persist.sample.eyetracking.log 0
settings put global sys.debug.watchdog 0
settings put global config.stats 0
settings put global persist.sys.loglevel 0
settings put global sys.log.app 0
settings put global trustkernel.log.state disable
settings put global persist.vendor.sys.reduce_qdss_log 1
settings put global persist.debug.trace 0
settings put global persist.mtk.wcn.dynamic.dump 0
settings put global persist.vendor.dpm.loglevel 0
settings put global persist.vendor.dpmhalservice.loglevel 0
settings put global persist.sys.ssr.restart_level 1
settings put global persist.sys.ap.restart_level 1
settings put global persist.vendor.ssr.enable_ramdumps 0
settings put global persist.anr.dumpthr 0
settings put global persist.sys.perf.debug false
settings put global persist.traced_perf.enable 0
settings put global vendor.bluetooth.startbtlogger false
settings put global hwui.print_config false
settings put global persist.asus.startlog 0
settings put global persist.no_privacy_log.disable true
settings put global persist.ylog.modem.shutdownlog 0
settings put global persist.sys.perf.debug false
settings put global persist.sys.logsystem.neversend 1
settings put global persist.sys.assert.enable false
settings put global persist.sys.assert.panic false
settings put global persist.sys.assert.state false
settings put global persist.sys.assert.enabletip 0
settings put global persist.sys.memory.debug.enable 0
settings put global sys.logbootcomplete 0
settings put global netstats_enabled 0
device_config put runtime_native_boot disable_lock_profiling true
device_config put latency_tracker enabled false
device_config put runtime_native_boot enable_perfetto false
settings put global kernel_cpu_thread_reader_num_buckets 0
settings put global disable_lock_profiling true
settings put global disable_app_profiler_pss_profiling true
settings put global log_history_size 0
settings put global max_buffer_size 0
settings put global metrics.reporting-mods 0
settings put global metrics.reporting-mods-server 0
settings put global metrics.reporting-num-mods 0
settings put global metrics.reporting-num-mods-server 0
settings put global metrics.write-to-statsd false
settings put global metrics.reporting-spec 0
settings put global metrics.reporting-spec-server 0
settings put global vendor.debug.enable.lm 0
settings put global app_usage_enabled 0
settings put global package_usage_stats_enabled 0
settings put global recent_usage_data_enabled 0
settings put global memory_usage_profiling_enabled 0
settings put global max_logcat_lines 0
settings put global persist.radio.adb_log_on 0
settings put global profiler.debugmonitor false
settings put global profiler.hung.dumpdobugreport false
settings put global logger_buffer_size 0
settings put system force_enable_pss_profiling 0
settings put global google_report_safetynet_status 0
settings put global upload_log_perf_metrics 0
settings put global storage_manager_active_duration 0
setprop debug.MB.running 0
setprop debug.MB.inner.running 0
setprop debug.level 0
setprop debug.performance false
setprop debug.assert 0
setprop debug.atrace.app_number 0
setprop debug.choreographer.skipwarning 100
setprop debug.hang.count 0
setprop debug.onetrace.native.tag 0
setprop debug.onetrace.tag 0
setprop debug.onetrace.version 0
setprop debug.performance.profile 0
setprop debug.lldb-rpc-server 0
setprop debug.mdlogger.Running 0
setprop debug.mono.log none
setprop debug.performance_schema 0
setprop debug.profiler.target_performance_percent 0
setprop debug.tracing.screen_state 0
setprop debug.vendor.nhmonitor.delay30dump true
setprop debug.vendor.nhmonitor.status false
setprop debug.wave.perfmonitor.mode 0
setprop debug.tracing.battery_status 0
cmd looper_stats disable
settings put global looper_stats enabled false
settings put global persist.mm.sta.enable 0
settings put global persist.brcm.ap_crash none
settings put global persist.brcm.cp_crash none
settings put global persist.brcm.log none
settings put global persist.log.tag.launcher FATAL
settings put global persist.log.tag F
settings put global persist.log.tag.StrictMode F
settings put global log_ao 0
settings put global log.redirect-stdio false
settings put global log.resolves 0
settings put global log.pm4 0
settings put global log.pm4mem 0
settings put global log.shaders 0
settings put global log.sc_dev 0
settings put global log.cffdump 0
settings put global log.cffdump_with_ifh 0
settings put global log.cffdump_no_memzero 0
settings put global log.dumpx 0
settings put global log.primitives 0
settings put global log_frame_info 0
settings put global log_mp4dectime 0
settings put global log_posttime 0
settings put global log_profile 0
settings put global log_playerdriver 0
settings put global log_metadatadriver 0
settings put global log_playerengine 0
settings put global log_datapath 0
settings put global log_mp4parsernode 0
settings put global log_basedecnode 0
settings put global log_audiodecnode 0
settings put global log_videodecnode 0
settings put global log_outputnode 0
settings put global log_outputnodeinputport 0
settings put global log_audiooutput 0
settings put global log_surfaceoutput 0
settings put global log_omxmp4 0
settings put global log_ao 0
settings put global log_fps_interval 0
settings put global log.shaders 0
settings put global log_frame_info 0
settings put global log.tag.stats_log 0
settings put global log.tag SUPPRESS
settings put global log.tag.debug SUPPRESS
settings put global log.tag.logcat SUPPRESS
settings put global log.tag.android SUPPRESS
settings put global log.tag.adb SUPPRESS
settings put global log.tag.APM_AudioPolicyManager SUPPRESS
settings put global log.tag.stats_log SUPPRESS
settings put global log.tag.BatchInternal SUPPRESS
setprop db.log.slow_query_threshold 0
setprop db.log.detailed 0
setprop log.tag.SQLiteLog SUPPRESS
setprop log.tag.SQLiteStatements SUPPRESS
setprop log.tag.SQLiteTime SUPPRESS
setprop log.tag.stats_log OFF
settings put global dalvik.vm.checkjni false
settings put global dalvik.vm.dexopt-flags m=y,o=f,v=n
settings put global dalvik.vm.execution-mode int:jit
settings put global dalvik.vm.check-dex-sum false
settings put global dalvik.vm.debug.alloc 0
settings put global dalvik.vm.dex2oat-minidebuginfo false
settings put global dalvik.vm.minidebuginfo false
settings put global dalvik.vm.deadlock-predict off
settings put global dalvik.vm.verify-bytecode false
settings put global dalvik.vm.usejit true
settings put global dalvik.vm.usejitprofiles true
settings put global dalvik.vm.boot-dex2oat-threads 8
settings put global dalvik.vm.dex2oat-threads 4
settings put global dalvik.vm.image-dex2oat-threads 4
settings put global dalvik.vm.dex2oat-thread_count 4
settings put global dalvik.vm.image-dex2oat-threads 4
settings put global dalvik.vm.dex2oat-filter everything
settings put global dalvik.vm.image-dex2oat-filter everything
settings put global dalvik.vm.systemuicompilerfilter everything
settings put global dalvik.vm.systemservercompilerfilter everything
settings put global pm.dexopt.first-boot everything
settings put global pm.dexopt.install everything
settings put global pm.dexopt.bg-dexopt everything
settings put global pm.dexopt.boot everything
settings put global pm.dexopt.ab-ota everything
settings put global pm.dexopt.shared everything
settings put global pm.dexopt.shared-apk everything
settings put global pm.dexopt.untrusted-apk everything
settings put global pm.dexopt.system-server everything
settings put global pm.dexopt.preopt everything
setprop debug.systemuicompilerfilter everything
settings put global dalvik.vm.dex2oat-flags "--compiler-backend=optimizing,--compiler-filter=everything"
settings put global dalvik.vm.image-dex2oat-flags --compiler-filter=everything
settings put global persist.bg.dexopt.enable true
settings put global dalvik.vm.heapgrowthlimit 384m
settings put global dalvik.vm.heapstartsize 24m
settings put global dalvik.vm.heapsize 512m
settings put global dalvik.vm.heaputilization 0.75
settings put global dalvik.vm.heaptargetutilization 0.42
settings put global dalvik.vm.heapminfree 8m
settings put global dalvik.vm.heapmaxfree 56m
settings put global dalvik.vm.dex2oat-Xms 64m
settings put global dalvik.vm.dex2oat-Xmx 512m
settings put global dalvik.vm.appdexformat odex
settings put global dalvik.vm.appimageformat lz4
settings put global dalvik.vm.execution-mode fast:jit
settings put global dalvik.vm.jmiopts fastinvoke
settings put global dalvik.vm.lockprof.threshold 250
settings put global dalvik.vm.dex2oat64.enabled true
settings put global dalvik.vm.dexopt.secondary true
settings put global dalvik.gc.type precise
settings put global dalvik.vm.stack-trace-dir /dev/null
settings put global dalvik.vm.stack-trace-file /dev/null
settings put global persist.sys.dalvik.vm.lib.2 libart.so
settings put global dev.pm.precompile_layouts 1
settings put global persist.miui.dexopt.first_use true
settings put global enable_app_launch_jit_mode 1
settings put global disable_compact_dex true
setprop debug.usejit true
settings put global vm.min_free_kbytes 4096
settings put global vm.oom_kill_allocating_task 0
settings put global vm.panic_on_oom 0
settings put global vm.dirty_background_ratio 8
settings put global vm.dirty_ratio 64
settings put global vm.vfs_cache_pressure 20
settings put global vm.overcommit_memory 0
settings put global vm.lowmem_reserve_ratio 96,96
settings put global vm.page-cluster 3
settings put global vm.overcommit_ratio 50
settings put global vm.min_free_order_shift 4
settings put global vm.laptop_mode 0
settings put global vm.block_dump 0
settings put global vm.oom_dump_tasks 1
settings put global vm.swappiness 20
settings put global vm.dirty_writeback_centisecs 2000
settings put global vm.dirty_expire_centisecs 1000
settings put global vm.compaction_proactiveness 50
settings put global vm.watermark_scale_factor 200
settings put global vm.vfs_cache_pressure 75
settings put global kernel.panic 30
settings put global kernel.panic_on_oops 1
settings put global kernel.msgmni 2048
settings put global kernel.msgmax 65536
settings put global kernel.random.read_wakeup_threshold 128
settings put global kernel.random.write_wakeup_threshold 256
settings put global kernel.shmmni 4096
settings put global kernel.shmall 2097152
settings put global kernel.shmmax 268435456
settings put global kernel.sem 500,512000,64,2048
settings put global kernel.sched_features 24189
settings put global kernel.hung_task_timeout_secs 30
settings put global kernel.sched_latency_ns 1000000
settings put global kernel.sched_min_granularity_ns 100000
settings put global kernel.sched_wakeup_granularity_ns 2000000
settings put global kernel.sched_compat_yield 1
settings put global kernel.sched_shares_ratelimit 256000
settings put global kernel.sched_child_runs_first 0
settings put global kernel.threads-max 524288
settings put global kernel.printk 0,0,0,0
settings put global fs.lease-break-time 20
settings put global fs.file-max 524288
settings put global fs.nr_open 1048576
settings put global fs.inotify.max_queued_events 32000
settings put global fs.inotify.max_user_instances 256
settings put global fs.inotify.max_user_watches 10240
settings put global vold.post_fs_data_done 1
settings put global storage_benchmark_interval 604800000
settings put global fstrim_mandatory_interval 2592000000
settings put global sys_storage_cache_max_bytes 524288000
settings put global sys_storage_cache_percentage 10
settings put global persist.sys.storage_preload 1
setprop debug.ums.hardware true
settings put global network_recommendations_enabled 0
settings put global network_scoring_ui_enabled 0
settings put global tether_offload_disabled 0
settings put global wifi_power_save 1
settings put global mobile_data_always_on 0
settings put global preferred_network_mode 9,9
settings put global radio.add_power_save 1
settings put global persist.radio.fd.counter 0
settings put global persist.radio.fd.off.counter 0
settings put global persist.radio.fd.r8.counter 0
settings put global bertahan.radio.fd.off.r8.counter 0
settings put global wifi.supplicant_scan_interval 300
settings put global default_restrict_background_data 1
settings put secure adaptive_connectivity_enabled 1
settings put global persist.cust.tel.eons 1
settings put global enable_cellular_on_boot 1
settings put system wifi_assistant 1
settings put global connectivity_metrics_buffer_size 0
cmd connectivity set-chain3-enabled false
settings put global wifi_coverage_extend_feature_enabled 0
settings put global wifi_suspend_optimizations_enabled 1
settings put global net.netfilter.nf_conntrack_tcp_timeout_established 3600
settings put global net.netfilter.nf_conntrack_max 65536
settings put global net.core.netdev_max_backlog 5000
settings put global net.core.netdev_budget 2500
settings put global net.core.netdev_budget_usecs 250
settings put global net.core.wmem_max 16777216
settings put global net.core.rmem_max 16777216
settings put global net.core.rmem_default 262144
settings put global net.core.wmem_default 262144
settings put global net.core.optmem_max 65536
settings put global net.core.netdev_max_backlog 250000
settings put global net.core.default_qdisc fq_codel
settings put global net.core.bpf_jit_enable 1
settings put global net.core.bpf_jit_harden 0
settings put global net.core.bpf_jit_kallsyms 0
settings put global net.core.tstamp_allow_data 0
settings put global net.core.somaxconn 1024
settings put global net.core.netdev_max_backlog 10000
settings put global net.core.dev_weight 64
settings put global net.core.dev_weight_rx_bias 1
settings put global net.core.dev_weight_tx_bias 1
settings put global udp_rmem_min 65536
settings put global udp_wmem_min 65536
settings put global net.unix.max_dgram_qlen 50
settings put global net.ipv4.tcp_fastopen 1
settings put global net.ipv4.tcp_available_congestion_control bbr
settings put global net.ipv4.tcp_congestion_control bbr
settings put global net.ipv4.tcp_recovery 1
settings put global net.ipv4.tcp_max_orphans 8192
settings put global net.ipv4.tcp_retrans_collapse 1
settings put global net.ipv4.ip_nonlocal_bind 1
settings put global net.ipv4.conf.all.rp_filter 0
settings put global net.ipv4.conf.default.rp_filter 0
settings put global net.ipv4.udp_mem 4096,87380,16777216
settings put global net.ipv4.tcp_dsack 1
settings put global net.ipv4.tcp_early_retrans 3
settings put global net.ipv4.tcp_mtu_probing 1
settings put global net.ipv4.tcp_slow_start_after_idle 0
settings put global net.ipv4.tcp_no_metrics_save 1
settings put global net.ipv4.conf.all.accept_source_route 0
settings put global net.ipv4.conf.all.accept_redirects 0
settings put global net.ipv4.conf.all.send_redirects 0
settings put global net.ipv4.conf.all.secure_redirects 0
settings put global net.ipv4.icmp_echo_ignore_broadcasts 1
settings put global net.ipv4.icmp_ignore_bogus_error_responses 1
settings put global net.ipv4.tcp_ecn 0
settings put global net.ipv4.route.flush 1
settings put global net.ipv4.tcp_rfc1337 1
settings put global net.ipv4.ip_no_pmtu_disc 0
settings put global net.ipv4.tcp_sack 1
settings put global net.ipv4.tcp_fack 1
settings put global net.ipv4.tcp_window_scaling 1
settings put global net.ipv4.tcp_timestamps 1
settings put global net.ipv4.tcp_rmem 4096,1310072,16777216
settings put global net.ipv4.tcp_wmem 4096,1310072,16777216
settings put global net.ipv4.tcp_mem 4096,1310072,16777216
settings put global net.ipv4.tcp_moderate_rcvbuf 1
settings put global net.ipv4.tcp_congestion_control bbr
settings put global net.ipv4.neigh.default.gc_thresh1 128
settings put global net.ipv4.neigh.default.gc_thresh2 512
settings put global net.ipv4.neigh.default.gc_thresh3 1024
settings put global net.ipv6.conf.all.disable_ipv6 0
settings put global net.ipv6.ip_nonlocal_bind 1
settings put global net.ipv6.conf.all.proxy_ndp 0
settings put global net.ipv6.conf.all.accept_ra 2
settings put global net.ipv6.conf.all.accept_ra_mtu 1
settings put global net.ipv6.conf.default.accept_ra_mtu 1
settings put global net.ipv6.conf.all.accept_source_route 0
settings put global net.ipv6.conf.all.accept_redirects 0
settings put global net.ipv6.conf.all.use_tempaddr 2
settings put global net.ipv6.conf.default.use_tempaddr 2
settings put global net.ipv6.icmp.echo_ignore_anycast 1
settings put global net.ipv6.icmp.echo_ignore_multicast 1
settings put global net.ipv6.tcp_ecn 0
settings put global net.ipv6.route.flush 1
settings put global net.ipv6.tcp_rfc1337 1
settings put global net.ipv6.ip_no_pmtu_disc 0
settings put global net.ipv6.tcp_sack 1
settings put global net.ipv6.tcp_fack 1
settings put global net.ipv6.tcp_window_scaling 1
settings put global net.ipv6.tcp_timestamps 1
settings put global net.ipv6.tcp_rmem 4096,1310072,16777216
settings put global net.ipv6.tcp_wmem 4096,1310072,16777216
settings put global net.ipv6.tcp_mem 4096,1310072,16777216
settings put global net.ipv6.tcp_moderate_rcvbuf 1
settings put global net.ipv6.neigh.default.gc_thresh1 128
settings put global net.ipv6.neigh.default.gc_thresh2 512
settings put global net.ipv6.neigh.default.gc_thresh3 1024
settings put global persist.radio.5g_mode_pref 2
settings put global persist.vendor.radio.5g_mode_pref 2
settings put system cloud_dns_happy_eyeballs_priority_enabled 1
settings put global net.tethering.noprovisioning true
settings put global config.disable_rtt true
settings put global persist.radio.oem_socket false
settings put global persist.vendor.radio.snapshot_enabled 0
settings put global persist.vendor.radio.snapshot_timer 0
settings put global persist.ims.disabled 1
settings put global telephony.lteOnCdmaDevice 1
settings put global persist.telephony.support.ipv6 1
settings put global persist.telephony.support.ipv4 1
settings put global persist.data_netmgrd_mtu 1500
settings put global persist.cne.feature 4
settings put global persist.sys.millet.handshake false
settings put global persist.sys.mms.compact_enable true
settings put global persist.sys.mms.bg_apps_limit 256
settings put global persist.sys.dun.override 0
settings put global persist.radio.oem_socket false
settings put global vendor.fm.a2dp.conc.disabled true
settings put global wifi.interface wlan0
settings put global persist.vendor.wifi.interrupt_test_mode false
settings put global persist.miui.wifi.upf.enable 1
settings put global persist.dpm.feature 0
settings put global persist.vendor.ims.disableUserAgent 1
settings put global persist.radio.apm_sim_not_pwdn 0
settings put global persist.radio.no_wait_for_card 1
settings put global persist.cellbroadcast.enabled false
settings put global wifi_scan_always_enabled 0
settings put global persist.radio.atfwd.start false
setprop debug.performance_schema_max_socket_classes 0
settings put global captive_portal_mode 1
settings put global captive_portal_detection_enabled 1
settings put global adaptive_connectivity_enabled 1
settings put global network_avoid_bad_wifi 1
cmd netpolicy set restrict-background true
settings put global network_prediction_enabled 0
settings put global wifi_scan_throttle_enabled 1
settings put global wifi_poor_connection_warning 1
settings put global wifi_verbose_logging_enabled 0
settings put global wifi_wakeup_enabled 0
settings put global force-hi-perf-mode 0
settings put global set-ipreach-disconnect 0
settings put global set-multipath-preference true
settings put global set-default-network-active true
settings put global set-emergency-call-state 0
settings put global set-emergency-callback-mode 0
settings put global force-softap-band 0
settings put system wifi_channel_utilization 0
settings put global wifi_country_code_priority 1
settings put global wifi_selectable_zone_enable 1
settings put global wifi_country_code_source 2
settings put global wifi_boost_5g 1
settings put global wifi_revert_country_code_on_cellular_loss 0
settings put global wifi_verbose_logging_enabled 0
settings put global wifi_safe_mode 0
settings put global wifi_dynamic_bw_switch 1
settings put global subscription_mode 0
settings put global sys.dfs.server.ctrl false
settings put global persist.vendor.wifienhancelog 0
settings put global persist.sys.wifi_track false
settings put global persist.vendor.wifi.interrupt_test_mode false
settings put global persist.miui.wifi.upf.enable 1
settings put global persist.sys.miuitcptracker.ctrl false
settings put global persist.vendor.wlan.multi_p2p true
settings put global persist.vendor.wifi.country JP
settings put global persist.vendor.wifi.reg_country JP
settings put global wifi_country_code JP
settings put global wifi_region JP
settings put global persist.sys.miui_mcc 9999
settings put global persist.sys.miui_mnc 9999
settings put global persist.sys.wifi.regdom.ignore_sim 1
settings put global sys.wifitracing.started 0
settings put global persist.vendor.baseband.reg 0
settings put global persist.vendor.wifi.reg_channels 0
settings put global persist.vendor.wifi.ignore_sim_country 1
settings put global persist.vendor.wifi.allow_chan_12_13 1
settings put global persist.vendor.wifi.enable_jp_ch14 1
settings put global persist.vendor.wifi.vht160_enable 1
settings put global persist.vendor.wifi.he80_160_enable 1
settings put global persist.vendor.wifi.6ghz.enable 1
settings put global persist.vendor.wifi.enable_11d_scan 0
settings put global persist.vendor.wifi.enable_11h 0
settings put global persist.vendor.wifi.ignore_reg_db 1
settings put global persist.vendor.debug.nan.enable 0
settings put global persist.vendor.debug.wlm.low_latency_flags 0x104
settings put global persist.vendor.sys.cnss.debug_level 0
settings put global persist.vendor.sys.cnss.dump_level 0
settings put global persist.vendor.wi-fi.logging.level 0
settings put global tcp.buffersize.default 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.wifi 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.lte 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.5g 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.nr 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.umts 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.evdo 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.evdo_a 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.evdo_b 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.gprs 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.edge 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.hsdpa 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.hsupa 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.hspa 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.hspap 4096,87380,256960,4096,16384,256960
settings put global tcp.buffersize.hsupa 4096,87380,256960,4096,16384,256960
