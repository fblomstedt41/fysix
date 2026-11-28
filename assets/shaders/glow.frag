// Single-pass glow: adds a blurred copy of the image on top of itself.
// Placeholder for the two-pass glow of wave W9 (FX_R14.12).
#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_texture;
uniform vec2 u_resolution;
uniform float u_amount;

varying vec2 v_texCoords;

void main() {
  vec2 texel = 1.0 / u_resolution;
  vec3 blurred = vec3(0.0);
  for (int x = -2; x <= 2; x++) {
    for (int y = -2; y <= 2; y++) {
      blurred += texture2D(u_texture, v_texCoords + vec2(float(x), float(y)) * texel * 1.5).rgb;
    }
  }
  blurred /= 25.0;
  vec3 colour = texture2D(u_texture, v_texCoords).rgb + blurred * u_amount;
  gl_FragColor = vec4(min(colour, vec3(1.0)), 1.0);
}
