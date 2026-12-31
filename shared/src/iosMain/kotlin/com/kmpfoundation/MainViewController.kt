package com.kmpfoundation

import androidx.compose.ui.viewinterop.UIKitViewController
import androidx.compose.ui.window.ComposeUIViewController
import com.kmpfoundation.ui.App
import platform.UIKit.UIViewController

/**
 * Um view controller para o app inteiro (ADR 0010). [devicePreview] vem do Swift porque o
 * `iosApp` depende do framework, e não o contrário. PascalCase: o Swift o chama como tipo.
 */
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun MainViewController(devicePreview: (deviceId: String) -> UIViewController): UIViewController =
    ComposeUIViewController {
        App(
            devicePreview = { deviceId, modifier ->
                UIKitViewController(factory = { devicePreview(deviceId) }, modifier = modifier)
            },
        )
    }
