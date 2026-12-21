Fysix 2 - third-party software
==============================

Fysix 2 is Copyright (c) 2026 Fysix 2. All rights reserved.

The game is built with the free software below. Each part is used under its
own licence, whose text is in this folder. Nothing listed here is changed by
Fysix 2; each is shipped as its makers publish it.

Component                  Version   Licence                     File
-------------------------  --------  --------------------------  ---------------------------------
libGDX                     1.14.2    Apache License 2.0          Apache-2.0.txt
  gdx-backend-lwjgl3, gdx-freetype, gdx-jnigen-loader 2.5.2, and libGDX's
  native library (libgdxarm64.dylib)
gdx-controllers            2.2.4     Apache License 2.0          Apache-2.0.txt
Jamepad                    2.26.5.0  Apache License 2.0          Apache-2.0.txt
  SDL 2.26.5, inside Jamepad's native library (libjamepadarm64.dylib)
                                     zlib licence                SDL2-zlib.txt
  SDL_GameControllerDB (gamecontrollerdb.txt)
                                     zlib licence                SDL_GameControllerDB-zlib.txt
VisUI                      1.5.9     Apache License 2.0          Apache-2.0.txt
Jackson (core, databind,   2.23      Apache License 2.0          Apache-2.0.txt, Jackson-NOTICE.txt
  annotations)
  FastDoubleParser, inside jackson-core
                                     MIT; parts under Boost 1.0  FastDoubleParser-MIT.txt,
                                                                 FastDoubleParser-ThirdParty.txt
  Schubfach, inside jackson-core
                                     MIT                         Schubfach-MIT.txt
LWJGL                      3.3.3     BSD 3-Clause                LWJGL-BSD-3-Clause.txt
GLFW, through LWJGL        3.4       zlib/libpng licence         GLFW-zlib.txt
OpenAL Soft, through LWJGL 1.23.1    GNU LGPL 2 (Library GPL);   OpenAL-Soft-LGPL-2.0.txt,
                                     parts BSD 3-Clause          OpenAL-Soft-BSD-3-Clause.txt
jemalloc, through LWJGL    5.3.0     BSD 2-Clause                jemalloc-BSD-2-Clause.txt
stb, through LWJGL                   MIT or public domain        stb-MIT-or-public-domain.txt
FreeType, inside                     FreeType License (FTL)      FreeType-FTL.txt
  gdx-freetype's native library (libgdx-freetypearm64.dylib)
JLayer (libGDX's build)    1.0.1     GNU LGPL 2.1                LGPL-2.1.txt
JOrbis                     0.0.17    GNU LGPL 2.1                LGPL-2.1.txt
The Java runtime           21.0.11   GNU GPL 2 with the          the runtime's own legal folder:
  (Eclipse Temurin, made             Classpath Exception         Contents/runtime/Contents/Home/legal/
  by jlink for the game)

The fonts, Audiowide and Titillium Web, are under the SIL Open Font License
1.1; their licences are in the folder "fonts" beside this one.

Portions of this software are copyright (c) The FreeType Project
(www.freetype.org). All rights reserved.

The libraries under the GNU LGPL
--------------------------------

OpenAL Soft (Contents/app/lwjgl-openal-3.3.3-natives-macos-arm64.jar), JLayer
(Contents/app/jlayer-1.0.1-gdx.jar) and JOrbis (Contents/app/jorbis-0.0.17.jar)
are loaded by the game as separate files, unchanged, and may be replaced with
other builds of the same libraries. Their source code is published by their
makers:

  OpenAL Soft  https://github.com/kcat/openal-soft (tag 1.23.1), built by LWJGL:
               https://github.com/LWJGL-CI/openal-soft
  JLayer       https://github.com/libgdx/jlayer-gdx
  JOrbis       http://www.jcraft.com/jorbis/

Where the other sources are
---------------------------

  libGDX            https://github.com/libgdx/libgdx
  gdx-controllers   https://github.com/libgdx/gdx-controllers
  Jamepad           https://github.com/libgdx/Jamepad
  SDL               https://github.com/libsdl-org/SDL
  VisUI             https://github.com/kotcrab/vis-ui
  Jackson           https://github.com/FasterXML/jackson
  LWJGL             https://github.com/LWJGL/lwjgl3
  GLFW              https://github.com/glfw/glfw
  jemalloc          https://github.com/jemalloc/jemalloc
  stb               https://github.com/nothings/stb
  FreeType          https://freetype.org
  Eclipse Temurin   https://adoptium.net
