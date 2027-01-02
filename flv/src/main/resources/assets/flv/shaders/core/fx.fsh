#version 150
uniform sampler2D Sampler0;
uniform float Time;
uniform float Mode;
in vec2 uv;
out vec4 fragColor;

vec3 hue(float h) {
    return clamp(abs(fract(h + vec3(0.0, 0.667, 0.333)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);
}
float rnd(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
// p: 0..1, y вниз
vec3 pic(vec2 p) {
    p = abs(mod(p + 1.0, 2.0) - 1.0);
    return texture(Sampler0, vec2(p.x, 1.0 - p.y)).rgb;
}
float luma(vec3 c) { return dot(c, vec3(0.3, 0.59, 0.11)); }

// разноцветные чёрточки
vec3 dashes(vec2 p, vec3 base, float amount) {
    vec2 grid = vec2(48.0, 74.0);
    float row = floor(p.y * grid.y);
    float x = p.x * grid.x + rnd(vec2(row, 1.0)) * 10.0 + Time * (rnd(vec2(row, 2.0)) - 0.5) * 6.0;
    vec2 cell = vec2(floor(x), row);
    vec2 f = vec2(fract(x), fract(p.y * grid.y));
    if (rnd(cell) < amount && f.x < 0.6 && f.y < 0.55) {
        return mix(hue(rnd(cell + 7.0)), base, 0.15);
    }
    return base;
}

void main() {
    vec2 p = uv;
    int mode = int(Mode + 0.5);
    vec3 c = pic(p);
    if (mode == 1) {
        // серый экран, кольца муара и радужные дуги
        float k = clamp((Time - 14.0) / 10.0, 0.0, 1.0);
        float d = length((p - vec2(0.55, -0.2)) * vec2(1.6, 1.0));
        float g = luma(pic(p + vec2(sin(p.y * 40.0 + Time * 3.0), 0.0) * 0.006 * (1.0 - k)));
        float rings = sin(d * 420.0 - Time * 6.0);
        g *= 1.0 - (0.28 - 0.2 * k) * step(0.0, rings) * smoothstep(0.35, 0.8, p.y);
        c = vec3(g);
        float arc = smoothstep(0.72, 1.0, sin(d * 9.0 - Time * 1.4)) * (1.0 - k);
        vec3 rain = hue(atan(p.y + 0.2, p.x - 0.55) * 5.0 + d * 2.0);
        c = mix(c, rain * (0.45 + 0.55 * step(0.0, sin(atan(p.y + 0.2, p.x - 0.55) * 160.0))), arc);
    } else if (mode == 2) {
        // цветные ромбы
        vec2 q = vec2(p.x * 16.0, p.y * 9.0) * 1.6;
        vec2 cell = floor(q);
        vec2 f = fract(q) - 0.5;
        float diamond = step(abs(f.x) + abs(f.y), 0.5);
        vec2 dc = floor(vec2(q.x + q.y, q.x - q.y));
        float h = fract((dc.x * 3.0 + dc.y * 5.0) / 11.0 + floor(Time * 2.0) * 0.13);
        vec3 tint = mix(hue(h), hue(fract((cell.x + cell.y * 3.0) / 7.0)), diamond * 0.6);
        vec3 light = 1.0 - (1.0 - c) * (1.0 - tint * 0.75);
        c = mix(light, c * (0.35 + tint), smoothstep(0.35, 0.75, p.y));
    } else if (mode == 3) {
        // шлейф к точке слева сверху
        float k = clamp((Time - 75.0) / 8.0, 0.0, 1.0);
        vec2 centre = vec2(0.3, 0.12) + 0.05 * vec2(sin(Time * 0.5), cos(Time * 0.7));
        vec2 d = p - centre;
        vec3 sum = vec3(0.0);
        for (int i = 0; i < 20; i++) {
            sum += pic(centre + d * (1.0 - float(i) * 0.03 * k));
        }
        c = sum / 20.0;
        float ray = rnd(vec2(floor(atan(d.y, d.x) * 90.0), 3.0));
        if (ray > 0.62) {
            c = mix(c, mix(hue(0.62 + ray * 0.2), vec3(1.0), 0.45), 0.55 * k * smoothstep(0.05, 0.4, length(d)));
        }
    } else if (mode == 4) {
        // розово-бирюзово-оранжевые цвета
        float t = floor(Time / 3.0);
        float l = luma(pic(p)) + (rnd(floor(p * vec2(640.0, 360.0)) + floor(Time * 10.0)) - 0.5) * 0.18;
        vec3 pink = vec3(0.86, 0.55, 0.78);
        vec3 teal = vec3(0.18, 0.55, 0.6);
        vec3 orange = vec3(0.9, 0.55, 0.22);
        vec3 blue = vec3(0.3, 0.55, 0.88);
        vec3 green = vec3(0.25, 0.5, 0.1);
        int v = int(mod(t, 3.0));
        vec3 dark = v == 0 ? teal : v == 1 ? green : blue;
        vec3 middle = v == 0 ? blue : v == 1 ? orange : vec3(0.55, 0.45, 0.2);
        vec3 bright = v == 0 ? pink : v == 1 ? teal : vec3(0.9, 0.6, 0.65);
        c = l < 0.3 ? dark : l < 0.55 ? middle : bright;
        c = mix(c, orange, 0.25 * step(0.6, p.y) * float(v == 2));
    } else if (mode == 5) {
        // картинка разбита на куски
        float k = clamp((Time - 135.0) / 6.0, 0.0, 1.0);
        float size = mix(5.0, 26.0, k);
        vec2 cell = floor(p * vec2(size, size * 0.75));
        float step_ = floor(Time * 4.0);
        vec2 off = vec2(rnd(cell + step_), rnd(cell.yx - step_)) - 0.5;
        c = pic(p * (1.0 + 2.0 * k) + off * 0.7);
        float pick = rnd(cell + step_ * 0.37);
        if (pick < 0.2) {
            c = c.gbr;
        } else if (pick < 0.32) {
            c = 1.0 - c;
        } else if (pick < 0.46) {
            c = mix(c, hue(rnd(cell + 3.0)), 0.8);
        }
        c = dashes(p, c, 0.25 * k);
    } else if (mode == 6) {
        // чернеющий экран с чёрточками
        float dark = clamp((Time - 170.0) / 9.0, 0.0, 1.0);
        float gone = step(rnd(floor(p * vec2(90.0, 120.0))), dark);
        c = mix(c * (1.0 - dark * 0.5), vec3(0.0), max(gone, smoothstep(0.75, 1.0, dark)));
        c = dashes(p, c, 0.08 + 0.3 * dark);
    } else if (mode == 7) {
        // закрученные круги
        float k = clamp((Time - 197.0) / 8.0, 0.0, 1.0);
        vec2 centre = vec2(0.5, 0.85);
        vec2 d = (p - centre) * vec2(1.78, 1.0);
        vec3 sum = vec3(0.0);
        for (int i = 0; i < 14; i++) {
            float a = float(i) * 0.028 * k;
            vec2 r = mat2(cos(a), sin(a), -sin(a), cos(a)) * d;
            sum += pic(centre + r / vec2(1.78, 1.0));
        }
        c = sum / 14.0;
        float dist = length(d);
        float a = atan(d.y, d.x) + Time * 0.15;
        float dots = step(0.35, sin(dist * 190.0)) * step(0.2, sin(a * 70.0 + dist * 30.0));
        c = mix(c, hue(floor(dist * 30.0) * 0.17 + floor(a * 11.0) * 0.07), dots * 0.5 * k);
        c = dashes(p, c, 0.1);
    }
    fragColor = vec4(c, 1.0);
}
