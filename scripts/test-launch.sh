#!/usr/bin/env bash
# Run after assembleDebug on a fresh, unlocked emulator.
set -euo pipefail

[[ "$(adb shell getprop ro.kernel.qemu)" == 1 ]] || {
    echo "Use a disposable Android emulator." >&2
    exit 1
}

launch_and_check() {
    adb shell am start -W -S -n "$pkg/com.mousammohan.paymesh.MainActivity"
    for _ in {1..12}; do
        sleep 2
        if adb shell uiautomator dump /data/local/tmp/paymesh-ui.xml &&
            adb exec-out cat /data/local/tmp/paymesh-ui.xml | grep -F "$1" >/dev/null; then
            adb shell pidof "$pkg"
            return 0
        fi
    done
    adb logcat -b crash -d
    return 1
}

for flavor in sms noSms; do
    pkg=com.mousammohan.paymesh
    if [[ "$flavor" == noSms ]]; then pkg+=.nosms; fi
    if adb shell pm path "$pkg" | grep -q '^package:'; then
        echo "Use an emulator without an existing $pkg installation." >&2
        exit 1
    fi
    adb install "app/build/outputs/apk/$flavor/debug/app-$flavor-debug.apk"
    launch_and_check 'Offline UPI'
    adb shell am force-stop "$pkg"
    store=files/datastore/paymesh_store.preferences_pb
    adb shell "run-as $pkg sh -c 'echo invalid > $store'"
    launch_and_check 'Try again'
    [[ "$(adb shell run-as "$pkg" cat "$store")" == invalid ]]
    adb uninstall "$pkg"
done
