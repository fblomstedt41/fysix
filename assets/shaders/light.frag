// Lights up what is drawn near each of up to MAX_LIGHTS sources (FX_R14.12). A light brightens
// what lies under it by its colour and strength, most at its centre and falling smoothly to
// nothing at its reach, (1 - d^2)^2 as Light.falloff in client-core; never past a colour's own full
// strength, so that no colour is washed to white; and a little of it also shows on the empty
// ground as a haze, in proportion to the room a point has left below its own full strength,
// (1 - brightest)^2, so that the haze does not wash a colour at full strength either. The same as
// Light.brighten; which sources there are and how strong is decided
// in client-core.
#ifdef GL_ES
precision mediump float;
#endif

// MAX_LIGHTS is defined by the program when the shader is compiled (FrameContext.MAX_LIGHTS).

uniform sampler2D u_texture;
uniform vec2 u_resolution;
uniform int u_lightCount;
uniform vec4 u_lights[MAX_LIGHTS];   // x, y, reach in pixels, strength
uniform vec3 u_colours[MAX_LIGHTS];
uniform float u_hazes[MAX_LIGHTS];   // how much of each light shows on the empty ground

varying vec2 v_texCoords;

void main() {
  vec2 pixel = v_texCoords * u_resolution;
  vec3 base = texture2D(u_texture, v_texCoords).rgb;
  vec3 light = vec3(0.0);
  vec3 haze = vec3(0.0);
  for (int i = 0; i < MAX_LIGHTS; i++) {
    if (i < u_lightCount) {
      float share = length(pixel - u_lights[i].xy) / u_lights[i].z;
      float near = max(1.0 - share * share, 0.0);
      vec3 falling = u_colours[i] * (u_lights[i].w * near * near);
      light += falling;
      haze += falling * u_hazes[i];
    }
  }
  vec3 lit = base * (1.0 + light);
  float top = max(max(lit.r, lit.g), lit.b);
  if (top > 1.0) {
    lit = lit / top;
  }
  float left = max(1.0 - max(max(lit.r, lit.g), lit.b), 0.0);
  lit += haze * (left * left);
  top = max(max(lit.r, lit.g), lit.b);
  if (top > 1.0) {
    lit = lit / top;
  }
  gl_FragColor = vec4(lit, 1.0);
}
