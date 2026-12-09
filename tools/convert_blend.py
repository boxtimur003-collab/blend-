import bpy, os, sys
from pathlib import Path

# Usage: blender -b input.blend --python convert_blend.py -- output.glb
args = sys.argv[sys.argv.index("--") + 1:]
if len(args) != 1:
    raise SystemExit("Expected output GLB path after --")
out = Path(args[0]).resolve()
out.parent.mkdir(parents=True, exist_ok=True)
bpy.ops.export_scene.gltf(
    filepath=str(out),
    export_format='GLB',
    export_image_format='AUTO',
    export_materials='EXPORT',
    export_texcoords=True,
    export_normals=True,
    export_tangents=True,
    export_cameras=False,
    export_lights=True,
)
print(f"Exported {out}")
