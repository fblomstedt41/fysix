// Bends the image along up to MAX_RINGS shockwave fronts (FX_R14.03, FX_R14.04).
// A front is a ring; pixels near it are pushed outward from the ring centre, most at the front
// itself and fading with a bell curve over the ring width.
#ifdef GL_ES
precision mediump float;
#endif

// MAX_RINGS is defined by the program when the shader is compiled (FrameContext.MAX_RINGS).

uniform sampler2D u_texture;
uniform vec2 u_resolution;
uniform int u_ringCount;
uniform vec4 u_rings[MAX_RINGS];      // x, y, radius, width in pixels
uniform float u_strengths[MAX_RINGS]; // largest displacement in pixels

varying vec2 v_texCoords;

void main() {
  vec2 pixel = v_texCoords * u_resolution;
  vec2 offset = vec2(0.0);
  for (int i = 0; i < MAX_RINGS; i++) {
    if (i < u_ringCount) {
      vec2 fromCentre = pixel - u_rings[i].xy;
      float distance = length(fromCentre);
      float t = (distance - u_rings[i].z) / u_rings[i].w;
      float weight = exp(-t * t);
      offset += (fromCentre / max(distance, 0.0001)) * weight * u_strengths[i];
    }
  }
  gl_FragColor = texture2D(u_texture, (pixel - offset) / u_resolution);
}
