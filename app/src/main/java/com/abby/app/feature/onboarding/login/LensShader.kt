package com.abby.app.feature.onboarding.login

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.asComposeRenderEffect

/**
 * Glass-lens refraction (Android 13+): magnifies the centre, bends the edges
 * and splits colour at the rim, like looking through a drop of water.
 */
@RequiresApi(33)
internal class LensShader {
    private val shader = RuntimeShader(AGSL)

    fun effect(
        width: Float,
        height: Float,
        strength: Float,
        aberration: Float,
    ): androidx.compose.ui.graphics.RenderEffect {
        shader.setFloatUniform("size", width, height)
        shader.setFloatUniform("strength", strength)
        shader.setFloatUniform("aberration", aberration)
        return RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }

    private companion object {
        const val AGSL = """
            uniform shader content;
            uniform float2 size;
            uniform float strength;
            uniform float aberration;

            half4 main(float2 coord) {
                float2 c = size * 0.5;
                float r = min(size.x, size.y) * 0.5;
                float2 d = (coord - c) / r;
                float len = length(d);
                if (len >= 1.0) { return half4(0.0); }

                // Fisheye: sample nearer the centre in the middle (magnify),
                // further out towards the rim (compress + bend).
                float f = 1.0 - strength + strength * 1.7 * len * len;
                float2 p = c + d * f * r;

                float2 ab = d * len * len * aberration;
                half4 base = content.eval(p);
                half4 rs = content.eval(p + ab);
                half4 bs = content.eval(p - ab);
                return half4(rs.r, base.g, bs.b, max(base.a, max(rs.a, bs.a)));
            }
        """
    }
}
