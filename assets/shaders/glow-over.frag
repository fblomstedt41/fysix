// The interface through the glow (FX_R16.16, docs/adr/0103): a clear layer of text and shapes, its
// colours already times how much they cover, with the tight and the wide halo of its bright parts
// added. Laid over the picture with (one, one less the layer's cover), so that the picture shows
// where the layer is clear and the halos add to it.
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
  vec3 colour = layer.rgb;
  colour += texture2D(u_tight, v_texCoords).rgb * u_amountTight;
  colour += texture2D(u_wide, v_texCoords).rgb * u_amountWide;
  gl_FragColor = vec4(min(colour, vec3(1.0)), layer.a);
}
