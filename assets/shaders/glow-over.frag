// The interface through the glow (FX_R16.16, docs/adr/0103 and its addendum): a clear layer of
// text and shapes, its colours already times how much they cover, with the tight and the wide halo
// of its bright parts added by the world's rule, in proportion to the room the layer's colour has
// left below full strength, (1 - brightest)^2, and scaled back if a channel would pass full: a
// colour at full strength keeps its own. Laid over the picture with (one, one less the layer's
// cover), so that the picture shows where the layer is clear and the halos add to it. The same as
// Glow.layer in client-core.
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
  vec4 layer = texture2D(u_texture, v_texCoords);
  vec3 halo = texture2D(u_tight, v_texCoords).rgb * u_amountTight;
  halo += texture2D(u_wide, v_texCoords).rgb * u_amountWide;
  float left = max(1.0 - max(max(layer.r, layer.g), layer.b), 0.0);
  vec3 sum = layer.rgb + halo * (left * left);
  float top = max(max(sum.r, sum.g), sum.b);
  if (top > 1.0) {
    sum = sum / top;
  }
  gl_FragColor = vec4(sum, layer.a);
}
