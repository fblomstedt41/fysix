// The glow's first copy (FX_R14.12): the picture at half size, four pixels averaged into one, and
// only what is brighter than the threshold, so that the ground does not glow.
#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_texture;
uniform vec2 u_texel;      // one pixel of the full picture
uniform float u_threshold;

varying vec2 v_texCoords;

void main() {
  vec3 sum = texture2D(u_texture, v_texCoords + vec2(-0.5, -0.5) * u_texel).rgb;
  sum += texture2D(u_texture, v_texCoords + vec2(0.5, -0.5) * u_texel).rgb;
  sum += texture2D(u_texture, v_texCoords + vec2(-0.5, 0.5) * u_texel).rgb;
  sum += texture2D(u_texture, v_texCoords + vec2(0.5, 0.5) * u_texel).rgb;
  gl_FragColor = vec4(max(sum * 0.25 - vec3(u_threshold), vec3(0.0)), 1.0);
}
