# Modo claro: Vibrant (colores vivos; texto sobre contenedores ~6:1). Modo oscuro: TonalSpot (contenedores oscuros).
# Antes era SchemeContent, que usaba el color semilla tal cual como contenedor (rojo #C62828 en Jitomate) y en
# oscuro dejaba contenedores neón (revisión de accesibilidad, 2026-12-20).
from materialyoucolor.scheme.scheme_vibrant import SchemeVibrant
from materialyoucolor.scheme.scheme_tonal_spot import SchemeTonalSpot
from materialyoucolor.dynamiccolor.material_dynamic_colors import MaterialDynamicColors as M
from materialyoucolor.hct import Hct
SEMILLAS = {"Jitomate": 0xFFC62828, "Mandarina": 0xFFEF6C00, "Jamaica": 0xFF8E2C6E, "MaizAzul": 0xFF3949AB}
ROLES = ["primary","onPrimary","primaryContainer","onPrimaryContainer","secondary","onSecondary","secondaryContainer","onSecondaryContainer","tertiary","onTertiary","tertiaryContainer","onTertiaryContainer","background","onBackground","surface","onSurface","surfaceVariant","onSurfaceVariant","outline","outlineVariant","inverseSurface","inverseOnSurface","inversePrimary","surfaceContainerLowest","surfaceContainerLow","surfaceContainer","surfaceContainerHigh","surfaceContainerHighest"]
for nombre, seed in SEMILLAS.items():
    for oscuro in (False, True):
        s = (SchemeTonalSpot if oscuro else SchemeVibrant)(Hct.from_int(seed), oscuro, 0.0)
        partes = []
        for r in ROLES:
            argb = getattr(M, r).get_argb(s) if hasattr(M, r) else getattr(M, r)().get_argb(s)
            # Contenedores con tonos fijos (claro 90/10, oscuro 30/90): Vibrant/TonalSpot dejaban contenedores
            # saturados en claro (texto "primary" encima a ~2.6:1) y pastel brillante en oscuro (revisión ronda 2).
            for base, paleta in (("primary", s.primary_palette), ("secondary", s.secondary_palette), ("tertiary", s.tertiary_palette)):
                if r == base + "Container":
                    argb = paleta.tone(30 if oscuro else 90)
                elif r == "on" + base[0].upper() + base[1:] + "Container":
                    argb = paleta.tone(90 if oscuro else 10)
            partes.append(f"{r} = Color(0x{argb & 0xFFFFFFFF:08X})")
        fn = "darkColorScheme" if oscuro else "lightColorScheme"
        print(f"private val {nombre}{'Oscuro' if oscuro else 'Claro'} = {fn}(\n    " + ",\n    ".join(partes) + ",\n)\n")
