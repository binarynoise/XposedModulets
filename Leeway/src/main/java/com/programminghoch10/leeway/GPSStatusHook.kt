@file:Suppress("PropertyName", "LocalVariableName")

package com.programminghoch10.leeway

import android.content.pm.InstallSourceInfo
import android.content.pm.PackageManager
import android.os.Build
import de.binarynoise.logger.Logger.log
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class GPSStatusHook : IXposedHookLoadPackage {
    val PACKAGE_NAME = "com.eclipsim.gpsstatus2"
    val PACKAGE_NAME_PRO = "com.eclipsim.gpstoolbox.pro"
    val PACKAGE_NAME_PLAYSTORE = "com.android.vending"
    
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != PACKAGE_NAME) return
        
        val ApplicationPackageManager = XposedHelpers.findClass("android.app.ApplicationPackageManager", lpparam.classLoader)
        val replaceTargetPackageHook: XC_MethodHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val packageName = param.args[0] as String
                if (packageName == PACKAGE_NAME_PRO) {
                    log("rewrite signature target package")
                    param.args[0] = PACKAGE_NAME
                }
            }
        }
        
        // this is required on app version < 14
        XposedHelpers.findAndHookMethod(
            ApplicationPackageManager,
            "getPackageInfo",
            String::class.java,
            Int::class.java,
            replaceTargetPackageHook,
        )
        
        // this is required on app version >= 14
        XposedHelpers.findAndHookMethod(
            ApplicationPackageManager,
            "getInstallSourceInfo",
            String::class.java,
            replaceTargetPackageHook,
        )
        
        XposedHelpers.findAndHookMethod(
            ApplicationPackageManager,
            "getInstallerPackageName",
            String::class.java,
            XC_MethodReplacement.returnConstant(PACKAGE_NAME_PLAYSTORE),
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            XposedHelpers.findAndHookMethod(
                InstallSourceInfo::class.java,
                "getInstallingPackageName",
                XC_MethodReplacement.returnConstant(PACKAGE_NAME_PLAYSTORE),
            )
            
            XposedHelpers.findAndHookMethod(
                InstallSourceInfo::class.java,
                "getInitiatingPackageName",
                XC_MethodReplacement.returnConstant(PACKAGE_NAME_PLAYSTORE),
            )
        }
        
        XposedHelpers.findAndHookMethod(
            ApplicationPackageManager,
            "checkSignatures",
            String::class.java,
            String::class.java,
            XC_MethodReplacement.returnConstant(PackageManager.SIGNATURE_MATCH),
        )
    }
}
