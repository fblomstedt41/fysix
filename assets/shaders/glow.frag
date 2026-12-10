// The glow in two steps (FX_R14.12): the tight halo and the wide halo, each blurred from a small
// copy of the picture's bright parts, added to the picture as much as the frame says.
#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_texture;
uniform sampler2D u_tight;
uniform sampler2D u_wide;
uniform float u_amountTight;
uniform float u_amountWide;

varying vec2 v_texCoords;

void main() {
  vec3 colour = texture2D(u_texture, v_texCoords).rgb;
  colour += texture2D(u_tight, v_texCoords).rgb * u_amountTight;
  colour += texture2D(u_wide, v_texCoords).rgb * u_amountWide;
  gl_FragColor = vec4(min(colour, vec3(1.0)), 1.0);
}
