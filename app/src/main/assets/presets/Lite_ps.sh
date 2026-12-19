#!/system/bin/sh
settings put global pm.sleep_mode 1
settings put system intelligent_sleep_mode 1
settings put system power_sleep_mode_enabled 1
settings put global doze.pulse.schedule 21600s
setprop debug.app.performance_restricted true
settings put global restricted_device_performance 1,1
cmd power set-mode 2
setprop debug.performance.tuning 2
settings put global android.os.adpf_platform_power_efficiency true
settings put global android.os.adpf_gpu_report_actual_work_duration true
settings put global android.os.adpf_use_fmq_channel false
settings put global android.os.adpf_use_fmq_channel_fixed false
settings put global android.os.adpf_fmq_eager_send false
settings put global android.os.adpf_hwui_gpu false
settings put global persist.sys.powmillet.enable true
settings put global vendor.power.pasr.enabled true
settings put global vendor.pasr.activemode.enabled true
settings put global vendor.power.pasr.enabled true
settings put global vendor.pasr.activemode.enabled true
settings put global battery_performance_mode 0
settings put global dynamic_power_savings_enabled 1
settings put global background_power_saving_enable 1
settings put system persist.sys_emc_mode power_saving
setprop debug.performance.cap 4
settings put global sys_uidcpupower 1
settings put system tran_cpupower_mode 2
settings put global persist.sys.cpu_perf_mode 2
setprop debug.hwui.perf_mode 2
settings put global hwc.gpu_perf_mode 2
settings put global sys.hwc.gpu_perf_mode 2
setprop debug.sf.perf_mode 2
settings put system speed_mode 0
setprop debug.sf.gpu_freq_index 2
setprop debug.sf.gpu_freq_indeks 2
setprop debug.mdpcomp.idletime 6550
setprop debug.sf.early_phase_limit 4
setprop debug.sf.max_igbp_list_size 8
setprop debug.sf.max_igbp_buffers 8
settings put global persist.device_config.activity_manager.use_compaction true
settings put global app_standby_enabled 1
settings put global cached_apps_freezer 1
settings put global app_auto_restriction_enabled 1
settings put global force_background_check true
device_config put activity_manager_native_boot use_freezer true
device_config put app_hibernation app_hibernation_enabled 1
settings put global app_restriction_enabled true
settings put global suspend.short_suspend_threshold_millis 2000
settings put global activity_launch_scheduler conservative
settings put global activity_start_boost_level low
settings put global zygote.critical_window.minute 2
settings put global sys.fflag.override.settings_enable_monitor_phantom_procs true
settings put system touch_prestart_opt_config '{featureDisable:false,bgExceptionInterceptDisable:false,touchDownPreStartBlackList:[disable_all_package]}'
settings put global usap_pool_refill_delay_ms 1000
settings put global usap_pool_size_min 1
settings put global usap_pool_size_max 2
settings put global uclamp_min_high_scheduling_group 15
settings put global uclamp_min_top_app 20
settings put global uclamp_min_latency_sensitive 25
settings put global sem_low_heat_mode 1
settings put global wallpaper_power_saver_mode 1
settings put global adaptive_battery_management_enabled 1
settings put global persist.sys.use_8bpp_alpha 1
setprop debug.hwui.enable_f16 false
settings put global game_driver_settings max_render_ahead 0
setprop debug.hwui.skip_empty_damage true
setprop debug.rs.precision rs_fp_relaxed
settings put global draw_pipeline_resync_frame 0
settings put global vendor.hwc.dpp.downscale 2
setprop debug.sf.enable_advanced_dithering 0
setprop debug.hwui.renderer_mode partial
settings put global persist.qfp.wup_display 0
settings put global persist.sys.cpu.renderthreads 2
setprop debug.hwui.render_thread_count 2
setprop debug.skia.num_render_threads 2
setprop debug.rs.max-threads 2
settings put secure refresh_rate_mode 1
settings put global persist.zygote.preload_threads 1
cmd device_config put runtime_native usap_pool_refill_delay_ms 550
cmd device_config put runtime_native usap_pool_size_min 0
cmd device_config put runtime_native usap_pool_size_max 0
setprop debug.ioprio 3
settings put global network_avoid_bad_wifi 0
settings put global network_watchlist_enabled 0
settings put global set-poll-rssi-interval-msecs 6500
settings put global wfc_ims_mode 2
