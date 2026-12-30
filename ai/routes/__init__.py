# Their main job is to tell Python that the folder is a package.
# # route package 
# That is perfectly fine.


# Better option for clean imports
# If you want cleaner imports, you can export the main functions from each package.
from .complaint_routes import complaint_bp
from .health_routes import health_bp
from .train_routes import train_bp

__all__ = ["complaint_bp", "health_bp", "train_bp"]