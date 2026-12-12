#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D InSampler;
uniform sampler2D InDepthSampler;

layout(std140) uniform TrailerConfig {
    float GradeWarm;
    float GradeCool;
    float Vignette;
    float Grain;
    float Chromatic;
    float FogStrength;
    float BloomStrength;
    float Contrast;
    float Saturation;
    float Flare;
    float DoFStrength;
};

in vec2 texCoord;

out vec4 fragColor;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);

float hash(vec2 p, float t) {
    p = fract(p * vec2(443.897, 441.423));
    p += dot(p, p.yx + 19.19);
    return fract((p.x + p.y) * p.x + t);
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
    return max(soft, linear) / max(l, 1e-4);
}

vec3 brightAt(vec2 uv, float w) {
    vec3 c = texture(InSampler, uv).rgb;
    return c * bloomWeight(c) * w;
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
    return (sum / max(total, 1e-4)) * vec3(0.75, 0.85, 1.05);
}

float sampleDepth(vec2 uv) {
    return texture(InDepthSampler, uv).r;
}

float focusDepth(vec2 texel) {
    vec2 t = texel * 2.0;
    float m = sampleDepth(texCoord);
    m = min(m, sampleDepth(texCoord + vec2( t.x, 0.0)));
    m = min(m, sampleDepth(texCoord + vec2(-t.x, 0.0)));
    m = min(m, sampleDepth(texCoord + vec2( 0.0, t.y)));
    m = min(m, sampleDepth(texCoord + vec2( 0.0,-t.y)));
    return m;
}

void main() {
    vec2 uv = texCoord;
    vec2 texel = 1.0 / max(ScreenSize, vec2(1.0));

    float d = sampleDepth(uv);
    bool sky = d > 0.9999;
    float coc = 0.0;
    if (DoFStrength > 0.001 && !sky) {
        coc = clamp(abs(d - focusDepth(texel)) * 90.0, 0.0, 1.0) * DoFStrength;
    }

    vec3 color;
    if (Chromatic > 0.001 && coc < 0.3) {
        vec2 dir = uv - vec2(0.5);
        float r = length(dir);
        float amt = Chromatic * 0.004 * smoothstep(0.15, 0.75, r);
        color.r = texture(InSampler, uv - dir * amt).r;
        color.g = texture(InSampler, uv).g;
        color.b = texture(InSampler, uv + dir * amt).b;
    } else {
        color = texture(InSampler, uv).rgb;
    }

    if (coc > 0.004) {
        float r = coc * 5.0;
        vec3 acc = color;
        acc += texture(InSampler, uv + texel * vec2( 1.0,  0.0) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2(-1.0,  0.0) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2( 0.0,  1.0) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2( 0.0, -1.0) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2( 0.7,  0.7) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2(-0.7,  0.7) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2( 0.7, -0.7) * r).rgb;
        acc += texture(InSampler, uv + texel * vec2(-0.7, -0.7) * r).rgb;
        color = acc * 0.125;
    }

    color *= 1.06;

    if (BloomStrength > 0.001) {
        color += bloom(uv, texel) * BloomStrength;
    }

    if (Flare > 0.001) {
        color += anamorphicStreak(uv, texel) * Flare * 0.55;
    }

    if (FogStrength > 0.001) {
        float horizon = exp(-pow((uv.y - 0.42) * 2.6, 2.0));
        vec3 haze = vec3(0.64, 0.72, 0.84);
        float dist = sky ? 0.0 : smoothstep(0.25, 0.985, d);
        float amt = clamp(FogStrength * (0.16 * horizon + 0.5 * dist), 0.0, 0.85);
        color = mix(color, haze, amt);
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

    color = aces(color);

    if (Vignette > 0.001) {
        float dv = length((uv - vec2(0.5)) * vec2(1.0, 1.15));
        float v = smoothstep(0.45, 0.98, dv);
        color *= 1.0 - Vignette * 0.5 * v;
        color = mix(color, vec3(dot(color, LUMA)), Vignette * 0.25 * v);
    }

    if (Grain > 0.001) {
        float t = fract(GameTime * 61.0);
        float g = hash(gl_FragCoord.xy, t) - 0.5;
        color += g * Grain * 0.085;
    }

    fragColor = vec4(color, 1.0);
}
