// One direction of the glow's blur (FX_R14.12): a bell curve of nine samples, read as five with
// the help of the texture's own smoothing between neighbouring pixels.
#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_texture;
uniform vec2 u_step;   // the direction, in texture units per sample

varying vec2 v_texCoords;

void main() {
  vec3 sum = texture2D(u_texture, v_texCoords).rgb * 0.2270270;
  sum += texture2D(u_texture, v_texCoords + u_step * 1.3846154).rgb * 0.3162162;
  sum += texture2D(u_texture, v_texCoords - u_step * 1.3846154).rgb * 0.3162162;
  sum += texture2D(u_texture, v_texCoords + u_step * 3.2307692).rgb * 0.0702703;
  sum += texture2D(u_texture, v_texCoords - u_step * 3.2307692).rgb * 0.0702703;
  gl_FragColor = vec4(sum, 1.0);
}
