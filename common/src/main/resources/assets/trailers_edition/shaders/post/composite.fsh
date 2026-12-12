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

out vec4 fragColor;

float hash(vec2 p) {
    p = fract(p * vec2(443.897, 441.423));
    p += dot(p, p.yx + 19.19);
    return fract((p.x + p.y) * p.x);
}

vec3 aces(vec3 x) {
    return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
}

vec3 bloomTap(vec2 uv, vec2 texel) {
    vec3 sum = vec3(0.0);
    sum += texture(In, uv + texel * vec2( 1.5,  0.0)).rgb;
    sum += texture(In, uv + texel * vec2(-1.5,  0.0)).rgb;
    sum += texture(In, uv + texel * vec2( 0.0,  1.5)).rgb;
    sum += texture(In, uv + texel * vec2( 0.0, -1.5)).rgb;
    sum += texture(In, uv + texel * vec2( 2.5,  2.5)).rgb;
    sum += texture(In, uv + texel * vec2(-2.5,  2.5)).rgb;
    sum += texture(In, uv + texel * vec2( 2.5, -2.5)).rgb;
    sum += texture(In, uv + texel * vec2(-2.5, -2.5)).rgb;
    return sum * 0.125;
}

void main() {
    vec2 uv = texCoord;
    vec3 color;
    if (Chromatic > 0.001) {
        vec2 dir = uv - vec2(0.5);
        float amt = Chromatic * 0.0025;
        color.r = texture(In, uv - dir * amt).r;
        color.g = texture(In, uv).g;
        color.b = texture(In, uv + dir * amt).b;
    } else {
        color = texture(In, uv).rgb;
    }

    if (BloomStrength > 0.001) {
        vec3 bright = max(bloomTap(uv, oneTexel * 2.0) - 0.55, vec3(0.0));
        color += bright * BloomStrength * 0.8;
    }

    if (FogStrength > 0.001) {
        float d = length(uv - vec2(0.5));
        vec3 haze = vec3(0.62, 0.70, 0.82);
        color = mix(color, haze, FogStrength * 0.25 * smoothstep(0.25, 0.95, d));
    }

    if (GradeWarm > 0.001) {
        color *= vec3(1.0 + 0.10 * GradeWarm, 1.0 + 0.02 * GradeWarm, 1.0 - 0.08 * GradeWarm);
    }
    if (GradeCool > 0.001) {
        color *= vec3(1.0 - 0.06 * GradeCool, 1.0 + 0.02 * GradeCool, 1.0 + 0.10 * GradeCool);
    }

    if (Tonemap > 0.5) {
        color = aces(color * 1.05);
    }

    if (Vignette > 0.001) {
        float d = length((uv - vec2(0.5)) * vec2(1.0, 1.15));
        color *= 1.0 - Vignette * 0.55 * smoothstep(0.45, 0.95, d);
    }

    if (Grain > 0.001) {
        float g = hash(gl_FragCoord.xy) - 0.5;
        color += g * Grain * 0.06;
    }

    fragColor = vec4(color, 1.0);
}
