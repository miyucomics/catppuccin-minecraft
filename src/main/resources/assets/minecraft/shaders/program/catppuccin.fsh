#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D LookupSampler;

in vec2 texCoord;
out vec4 fragColor;

const float LEVEL = 14.0;
const float STEPS = LEVEL * LEVEL;
const float TILE_SIZE = LEVEL * LEVEL;
const float IMAGE_SIZE = LEVEL * LEVEL * LEVEL;

void main() {
	vec4 original = texture(DiffuseSampler, texCoord);
	vec3 color = round(original.rgb * (STEPS - 1.0));

	float u = color.r + mod(color.g, LEVEL) * TILE_SIZE;
	float v = color.b * LEVEL + floor(color.g / LEVEL);

	vec2 flooredUVs = floor(vec2(u, v)) + 0.5;
	vec2 lutcoord = flooredUVs / IMAGE_SIZE;

	fragColor = texture(LookupSampler, lutcoord);
}