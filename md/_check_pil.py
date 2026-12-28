# -*- coding: utf-8 -*-
from PIL import Image
print("pil-ok", Image.__version__ if hasattr(Image, "__version__") else "no-ver")
