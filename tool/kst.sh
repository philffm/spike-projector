#!/system/bin/sh
export CLASSPATH=/data/local/tmp/kst/kst.jar:/system_ext/framework/com.xgimi.api.jar
exec app_process / Kst "$@"
