// The glow in two steps (FX_R14.12): the tight halo and the wide halo, each blurred from a small
// copy of the picture's bright parts, added to the picture as much as the frame says, and in
// proportion to the room each point has left below its own full strength, (1 - brightest)^2: a
// halo on the dark ground, nothing on a colour at full strength, so that a ship on a flash keeps
// its colour and a filled shape its own (FX_R14.17, FX_R14.19). The same as Glow.add in
// client-core.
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
  vec3 halo = texture2D(u_tight, v_texCoords).rgb * u_amountTight;
  halo += texture2D(u_wide, v_texCoords).rgb * u_amountWide;
  float left = max(1.0 - max(max(colour.r, colour.g), colour.b), 0.0);
  vec3 sum = colour + halo * (left * left);
  float top = max(max(sum.r, sum.g), sum.b);
  if (top > 1.0) {
    sum = sum / top;
  }
  gl_FragColor = vec4(sum, 1.0);
}
