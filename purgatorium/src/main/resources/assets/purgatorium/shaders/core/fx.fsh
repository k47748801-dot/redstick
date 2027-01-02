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
vec3 pic(vec2 p) {
    p = abs(mod(p + 1.0, 2.0) - 1.0);
    return texture(Sampler0, vec2(p.x, 1.0 - p.y)).rgb;
}
float diamond(vec2 q) {
    vec2 f = abs(fract(q) - 0.5);
    return f.x + f.y;
}

void main() {
    vec2 p = uv;
    float t = Time;
    int mode = int(Mode + 0.5);
    vec3 c = pic(p);
    if (mode == 1) {
        // цвета «плывут» ступеньками
        vec2 q = p + vec2(sin(p.y * 13.0 + t) * 0.004, cos(p.x * 9.0 + t) * 0.004);
        c = floor(pic(q) * 5.0) / 5.0;
        c = mix(c, c.brg, step(0.4, sin(p.x * 6.0 + p.y * 17.0 + t * 2.0)) * 0.6);
    } else if (mode == 2) {
        // сине-фиолетовый негатив
        c = vec3(1.0) - c;
        c = vec3(c.r * 0.5, c.g * 0.3, min(1.0, c.b + 0.45));
    } else if (mode == 3) {
        // тёмный глюк с сеткой
        float band = rnd(vec2(floor(p.y * 14.0), floor(t * 6.0)));
        c = pic(p + vec2((band - 0.5) * 0.15, 0.0)) * 0.25;
        c += hue(band) * step(0.93, fract(p.x * 22.0 + sin(p.y * 9.0 + t))) * 0.7;
        c += vec3(0.0, 0.6, 0.1) * step(abs(p.y - 0.5 - 0.2 * sin(p.x * 11.0 + t * 3.0)), 0.006);
    } else if (mode == 4) {
        // калейдоскоп
        vec2 d = p - 0.5;
        vec2 m = vec2(abs(d.x), abs(d.y));
        float a = atan(m.y, m.x);
        float r = length(d);
        vec2 q = floor((0.5 + m) * vec2(90.0, 60.0)) / vec2(90.0, 60.0);
        c = pic(q + 0.1 * vec2(sin(r * 20.0 - t * 3.0), cos(a * 8.0 + t)));
        vec3 tint = hue(a * 1.6 + floor(r * 9.0 - t * 2.0) * 0.17 + floor(t / 3.0) * 0.31);
        c = mix(c, tint * (0.5 + c), 0.65);
    } else if (mode == 5) {
        // цветные кольца вокруг середины
        vec2 d = (p - vec2(0.5, 0.4)) * vec2(1.78, 1.0);
        float r = length(d);
        vec3 ring = hue(r * 1.5 - t * 0.4);
        c = mix(c, ring, 0.7 * smoothstep(0.8, 0.1, r) * (0.5 + 0.5 * sin(r * 14.0 - t * 4.0)));
    } else if (mode == 6) {
        // яркие кубики-пиксели
        vec2 size = vec2(48.0, 27.0);
        vec2 cell = floor(p * size);
        float column = rnd(vec2(floor(p.x * 24.0), floor(t * 5.0)));
        vec3 s = pic((cell / size) + vec2(0.0, (column - 0.5) * 0.25));
        s = s * 1.8 + (vec3(rnd(cell), rnd(cell + 5.0), rnd(cell + 9.0)) - 0.5) * 0.5;
        c = clamp(s, 0.0, 1.0);
    } else if (mode == 7) {
        // радуга
        vec2 d = (p - vec2(0.4 + 0.2 * sin(t), -0.1)) * vec2(1.4, 1.0);
        float r = length(d);
        c = mix(c, hue(r * 2.2 - t * 0.3), 0.75 * smoothstep(1.2, 0.3, r));
    } else if (mode == 8) {
        // ромбы и осколки
        float step_ = floor(t * 4.0);
        vec2 q = p * vec2(7.0, 4.0) + vec2(0.0, sin(t) * 0.5);
        vec2 cell = floor(q);
        float inside = step(diamond(q), 0.5);
        vec2 off = vec2(rnd(cell + step_), rnd(cell.yx + step_)) - 0.5;
        c = pic(p + off * 0.35);
        float pick = rnd(floor(q * 2.0) + step_ * 0.7 + inside);
        c = pick < 0.25 ? c.gbr : pick < 0.45 ? 1.0 - c.brg : pick < 0.75 ? c * 0.4 + hue(rnd(cell + inside + step_)) * 0.7 : c;
        float grain = rnd(floor(p * vec2(240.0, 135.0)) + step_);
        if (grain > 0.9) c = hue(grain * 13.0);
    } else if (mode == 9) {
        // сплошные цвета, иногда с шумом
        float n = floor(t / 3.0);
        vec3 base = hue(rnd(vec2(n, 1.0))) * (0.25 + 0.65 * rnd(vec2(n, 2.0)));
        base = mix(base, vec3(rnd(vec2(n, 3.0))), 0.25);
        c = base;
        if (rnd(vec2(n, 4.0)) > 0.65) {
            vec2 cell = floor(p * vec2(220.0, 124.0)) + floor(t * 8.0);
            c = mix(base, hue(rnd(cell)), step(0.5, rnd(cell + 1.0)) * 0.8);
        }
    } else if (mode == 11) {
        // разорванные полосы
        float row = floor(p.y * 18.0);
        float r = rnd(vec2(row, floor(t * 5.0)));
        if (r > 0.6) {
            c = pic(p + vec2((r - 0.8) * 1.2, 0.0));
            c = r > 0.85 ? c.brg : c;
        }
    } else if (mode == 10) {
        vec2 q = p * vec2(16.0, 9.0);
        if (t < 645.0 || t >= 762.0) {
            c = vec3(rnd(floor(p * vec2(320.0, 180.0)) + floor(t * 20.0)));
        } else if (t < 654.0) {
            float r = length(fract(p * vec2(5.0, 3.0) + vec2(t * 0.1, 0.0)) - 0.5);
            float r2 = abs(fract(p.x * 5.0 + t * 0.1) - 0.5) + abs(fract(p.y * 3.0) - 0.5);
            c = hue(r * 2.5 + r2 - t * 0.6);
        } else if (t < 663.0) {
            vec2 s = p * vec2(6.0, 4.0) + t * 0.2;
            float a = step(fract(s.x), fract(s.y));
            float b = step(fract(s.x + s.y), 0.5);
            c = hue((floor(s.x) + floor(s.y) * 2.0) * 0.33 + a * 0.33) * (0.6 + 0.4 * b);
        } else if (t < 672.0) {
            float v = sin(q.x * 2.0 + t * 2.0) * sin(q.y * 2.0) + 0.3 * sin(q.x + q.y + t * 3.0);
            c = mix(vec3(0.15, 0.1, 0.95), vec3(0.9, 0.05, 0.85), clamp(v + 0.5, 0.0, 1.0));
        } else if (t < 681.0) {
            vec2 s = floor(vec2(q.x + q.y, q.x - q.y + t * 2.0));
            c = hue((s.x + s.y) * 0.07 + rnd(s) * 0.25 + t * 0.2);
            c *= 0.75 + 0.25 * step(diamond(q), 0.5);
        } else if (t < 690.0) {
            float bar = 0.6 + 0.4 * step(0.15, fract(p.x * 7.0 + sin(t) * 0.2));
            c = mix(vec3(1.0), vec3(0.45, 1.0, 0.97), bar * (0.6 + 0.4 * rnd(vec2(floor(p.x * 90.0), floor(t * 6.0)))));
        } else if (t < 699.0) {
            if (p.y > 0.55 + 0.1 * sin(t * 2.0)) {
                c = vec3(0.97);
            } else {
                c = mix(vec3(0.15, 0.15, 0.9), vec3(0.55, 0.3, 0.7), rnd(vec2(floor(p.x * 110.0), floor(t * 5.0))));
                c *= 0.7 + 0.3 * step(0.2, fract(p.x * 13.0));
            }
        } else if (t < 708.0) {
            vec2 cell = floor(p * vec2(96.0, 54.0) + vec2(0.0, floor(t * 10.0)));
            float stripe = 0.5 + 0.5 * sin(p.x * 55.0);
            c = mix(vec3(0.35, 0.5, 0.25), vec3(0.85, 0.7, 0.55), rnd(cell)) * (0.6 + 0.5 * stripe);
        } else if (t < 717.0) {
            vec2 s = vec2(q.x + q.y, q.x - q.y) * 0.4 + t * 0.3;
            vec2 f = abs(fract(s) - 0.5);
            float line = 1.0 - smoothstep(0.0, 0.18, 0.5 - max(f.x, f.y));
            c = mix(vec3(0.5, 0.75, 0.3), vec3(1.0, 0.15, 0.25), line);
            c = mix(c, vec3(1.0, 0.9, 0.2), line * step(0.35, f.x) * step(0.35, f.y));
        } else if (t < 735.0) {
            float a = atan(p.y - 1.4, p.x - 1.2);
            float r = length(p - vec2(1.2, 1.4));
            float w = sin(a * 60.0 + r * 9.0 + sin(r * 6.0 - t) * 3.0);
            c = vec3(0.65 + 0.33 * w);
        } else {
            vec2 s = vec2(q.x + q.y, q.x - q.y) * 0.55 + vec2(t * 0.6, sin(t) * 0.5);
            float a = mod(floor(s.x) + floor(s.y), 2.0);
            float g = (0.15 + 0.6 * a) * (0.6 + 0.8 * diamond(s)) + 0.12 * mod(floor(s.x * 2.0) + floor(s.y * 2.0), 2.0);
            c = vec3(0.0, g, 0.03);
        }
    }
    fragColor = vec4(c, 1.0);
}
