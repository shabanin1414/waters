#version 150

#moj_import <light.glsl>
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform int FogShape;
uniform float GameTime;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out vec4 normal;

void main() {
    vec3 pos = Position + ChunkOffset;
    vec4 color = Color;

    // Только реалистичная вода (альфа 179/255) и только верхние вершины
    if (abs(Color.a - 179.0 / 255.0) < 0.002 && fract(Position.y) > 0.01) {
        float k = 6.2831853 / 16.0;   // период 16 блоков: без швов между чанками
        float t = GameTime * 6.2831853;
        float wave = sin(k * (Position.x * 2.0 + Position.z) + t * 500.0) * 0.55
                   + sin(k * (Position.z * 3.0 - Position.x) + t * 700.0) * 0.30
                   + sin(k * (Position.x + Position.z) * 5.0 + t * 1100.0) * 0.15;
        pos.y += wave * 0.07 - 0.03;
        // гребни светлее
        color.rgb = mix(color.rgb, vec3(0.85, 0.93, 1.0), smoothstep(0.45, 1.0, wave) * 0.45);
    }

    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);
    vertexDistance = fog_distance(ModelViewMat, pos, FogShape);
    vertexColor = color * minecraft_sample_lightmap(Sampler2, UV2);
    texCoord0 = UV0;
    normal = ProjMat * ModelViewMat * vec4(Normal, 0.0);
}
