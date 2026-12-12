#version 150

in vec2 texCoord;
in vec2 oneTexel;

uniform sampler2D In;

uniform float Tonemap;
uniform float GradeWarm;
uniform float GradeCool;
uniform float Vignette;
uniform float Grain;
uniform float Chromatic;
uniform float FogStrength;
uniform float BloomStrength;
uniform float Contrast;
uniform float Saturation;
uniform float Flare;

out vec4 fragColor;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);

float hash(vec2 p) {
    p = fract(p * vec2(443.897, 441.423));
    p += dot(p, p.yx + 19.19);
    return fract((p.x + p.y) * p.x);
}

vec3 aces(vec3 x) {
    return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
}

float bloomWeight(vec3 c) {
    float l = dot(c, LUMA);
    float t = 0.55;
    float knee = t * 0.6;
    float soft = clamp(l - t + knee, 0.0, 2.0 * knee);
    soft = soft * soft / (4.0 * knee);
    float linear = max(l - t, 0.0);
    float w = max(soft, linear) / max(l, 1e-4);
    return w;
}

vec3 brightAt(vec2 uv, float scale) {
    vec3 c = texture(In, uv).rgb;
    return c * bloomWeight(c) * scale;
}

vec3 bloom(vec2 uv, vec2 texel) {
    vec3 tight = vec3(0.0);
    tight += brightAt(uv + texel * vec2( 1.5,  0.0), 1.0);
    tight += brightAt(uv + texel * vec2(-1.5,  0.0), 1.0);
    tight += brightAt(uv + texel * vec2( 0.0,  1.5), 1.0);
    tight += brightAt(uv + texel * vec2( 0.0, -1.5), 1.0);
    tight += brightAt(uv + texel * vec2( 2.5,  2.5), 1.0);
    tight += brightAt(uv + texel * vec2(-2.5,  2.5), 1.0);
    tight += brightAt(uv + texel * vec2( 2.5, -2.5), 1.0);
    tight += brightAt(uv + texel * vec2(-2.5, -2.5), 1.0);
    tight *= 0.125;

    vec3 wide = vec3(0.0);
    wide += brightAt(uv + texel * vec2( 6.0,  3.0), 1.0);
    wide += brightAt(uv + texel * vec2(-6.0,  3.0), 1.0);
    wide += brightAt(uv + texel * vec2( 6.0, -3.0), 1.0);
    wide += brightAt(uv + texel * vec2(-6.0, -3.0), 1.0);
    wide += brightAt(uv + texel * vec2( 0.0,  7.0), 1.0);
    wide += brightAt(uv + texel * vec2( 0.0, -7.0), 1.0);
    wide *= 0.166;

    return tight * 0.65 + wide * 0.35;
}

vec3 anamorphicStreak(vec2 uv, vec2 texel) {
    vec3 sum = vec3(0.0);
    float total = 0.0;
    for (int i = 1; i <= 6; i++) {
        float d = float(i * i) * 1.6;
        float w = 1.0 / (1.0 + float(i) * 0.9);
        sum += brightAt(uv + texel * vec2( d, 0.0), w);
        sum += brightAt(uv + texel * vec2(-d, 0.0), w);
        total += 2.0 * w;
    }
    vec3 streak = sum / max(total, 1e-4);
    return streak * vec3(0.75, 0.85, 1.05);
}

void main() {
    vec2 uv = texCoord;
    vec2 center = vec2(0.5);

    vec3 color;
    if (Chromatic > 0.001) {
        vec2 dir = uv - center;
        float r = length(dir);
        float amt = Chromatic * 0.004 * smoothstep(0.15, 0.75, r);
        color.r = texture(In, uv - dir * amt).r;
        color.g = texture(In, uv).g;
        color.b = texture(In, uv + dir * amt).b;
    } else {
        color = texture(In, uv).rgb;
    }

    color *= 1.06;

    if (BloomStrength > 0.001) {
        color += bloom(uv, oneTexel) * BloomStrength;
    }

    if (Flare > 0.001) {
        color += anamorphicStreak(uv, oneTexel) * Flare * 0.55;
    }

    if (FogStrength > 0.001) {
        float horizon = exp(-pow((uv.y - 0.42) * 2.6, 2.0));
        vec3 haze = vec3(0.64, 0.72, 0.84);
        color = mix(color, mix(color, haze, 0.45), FogStrength * 0.30 * horizon);
        color += haze * FogStrength * 0.05 * horizon;
    }

    if (Contrast > 0.001) {
        color = mix(color, smoothstep(vec3(0.0), vec3(1.0), color), Contrast * 0.55);
    }

    if (GradeWarm > 0.001) {
        color *= vec3(1.0 + 0.06 * GradeWarm, 1.0 + 0.015 * GradeWarm, 1.0 - 0.05 * GradeWarm);
    }
    if (GradeCool > 0.001) {
        color *= vec3(1.0 - 0.045 * GradeCool, 1.0 + 0.015 * GradeCool, 1.0 + 0.07 * GradeCool);
    }

    float l = dot(color, LUMA);
    float shadowW = 1.0 - smoothstep(0.0, 0.5, l);
    float highW = smoothstep(0.45, 1.0, l);
    vec3 shadowTint = vec3(0.93, 0.995, 1.09);
    vec3 highTint = vec3(1.09, 1.005, 0.90);
    color = mix(color, color * shadowTint, 0.45 * shadowW * (0.6 + GradeCool));
    color = mix(color, color * highTint, 0.45 * highW * (0.6 + GradeWarm));

    color = mix(vec3(l), color, Saturation);

    if (Tonemap > 0.5) {
        color = aces(color);
    }

    if (Vignette > 0.001) {
        float d = length((uv - center) * vec2(1.0, 1.15));
        float v = smoothstep(0.45, 0.98, d);
        color *= 1.0 - Vignette * 0.5 * v;
        color = mix(color, vec3(dot(color, LUMA)), Vignette * 0.25 * v);
    }

    if (Grain > 0.001) {
        float t = fract(sin(dot(uv * vec2(1234.0, 5678.0), vec2(12.9898, 78.233))) * 43758.5453);
        float g = hash(gl_FragCoord.xy) - 0.5;
        color += (g * 0.7 + t * 0.3 - 0.15) * Grain * 0.085;
    }

    fragColor = vec4(color, 1.0);
}
