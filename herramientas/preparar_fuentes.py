#!/usr/bin/env python3
"""Prepara las fuentes de la app a partir de los archivos oficiales de Google Fonts.

Outfit y Oswald vienen como fuentes *variables* (un archivo con todos los pesos).
Android 8 se lleva mejor con un archivo fijo por peso, así que de cada una
sacamos solo los pesos que usa la app. Share Tech Mono se copia tal cual.

Uso:
    1. Descarga de https://github.com/google/fonts (carpeta ofl/):
         ofl/outfit/Outfit[wght].ttf
         ofl/oswald/Oswald[wght].ttf
         ofl/sharetechmono/ShareTechMono-Regular.ttf
       y ponlas juntas en una carpeta, por ejemplo ~/Descargas/fuentes.
    2. python3 herramientas/preparar_fuentes.py ~/Descargas/fuentes

Necesita fontTools:  pip install fonttools
"""

import shutil
import sys
from pathlib import Path

from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

# Carpeta de recursos de fuentes de Android (relativa a la raíz del proyecto).
DESTINO = Path(__file__).resolve().parent.parent / "app/src/main/res/font"

# (archivo variable, peso, nombre del recurso en Android)
# Android exige nombres en minúsculas, con letras, números y guion bajo.
PESOS = [
    ("Outfit[wght].ttf", 200, "outfit_extralight.ttf"),
    ("Outfit[wght].ttf", 300, "outfit_light.ttf"),
    ("Outfit[wght].ttf", 400, "outfit_regular.ttf"),
    ("Oswald[wght].ttf", 600, "oswald_semibold.ttf"),
]
COPIAR = [("ShareTechMono-Regular.ttf", "share_tech_mono.ttf")]


def main() -> None:
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    origen = Path(sys.argv[1]).expanduser()
    DESTINO.mkdir(parents=True, exist_ok=True)

    for archivo, peso, nombre in PESOS:
        fuente = TTFont(origen / archivo)
        # "Congela" el eje de peso (wght) en un solo valor.
        fija = instantiateVariableFont(fuente, {"wght": peso}, updateFontNames=True)
        fija.save(DESTINO / nombre)
        print(f"{nombre:24s} ← {archivo} con peso {peso}")

    for archivo, nombre in COPIAR:
        shutil.copyfile(origen / archivo, DESTINO / nombre)
        print(f"{nombre:24s} ← {archivo} (copia sin cambios)")


if __name__ == "__main__":
    main()
