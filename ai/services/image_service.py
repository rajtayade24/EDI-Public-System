import os
from typing import Any, Dict, Optional, Tuple
from PIL import Image

from config import (
    ALLOWED_EXTENSIONS,
    ALLOWED_IMAGE_FORMATS,
    MAX_FILE_SIZE_MB,
    MAX_IMAGE_DIMENSION,
    MIN_IMAGE_DIMENSION,
)
from schemas import PayloadValidationError
from utils.helpers import allowed_file


def _rewind_stream(file) -> None:
    stream = getattr(file, "stream", None) or file
    if hasattr(stream, "seek"):
        try:
            stream.seek(0)
        except Exception:
            pass


def validate_image_upload(file) -> Dict[str, Any]:
    """
    Validate extension, byte size, actual decoded image format, and pixel bounds,
    always rewinding the underlying stream back to byte 0 afterwards.
    """
    if not file or not getattr(file, "filename", None):
        raise PayloadValidationError("Uploaded image file is empty", 400)

    if not allowed_file(file.filename, ALLOWED_EXTENSIONS):
        raise PayloadValidationError("Unsupported image extension; allowed: png, jpg, jpeg, webp", 400)

    stream = getattr(file, "stream", None) or file
    try:
        stream.seek(0, os.SEEK_END)
        size_bytes = stream.tell()
        stream.seek(0)

        if size_bytes <= 0:
            raise PayloadValidationError("Uploaded image file must not be empty", 400)

        max_bytes = MAX_FILE_SIZE_MB * 1024 * 1024
        if size_bytes > max_bytes:
            raise PayloadValidationError(
                f"Image exceeds maximum allowed size of {MAX_FILE_SIZE_MB} MB",
                413,
            )

        try:
            with Image.open(stream) as img:
                img_format = (img.format or "").upper()
                img.verify()
        except PayloadValidationError:
            raise
        except Exception:
            raise PayloadValidationError("Uploaded file is not a valid or readable image", 400)

        if img_format not in ALLOWED_IMAGE_FORMATS:
            raise PayloadValidationError("Unsupported actual image format", 400)

        stream.seek(0)
        try:
            with Image.open(stream) as img:
                width, height = img.size
        except Exception:
            raise PayloadValidationError("Unable to read image dimensions", 400)

        if (
            width < MIN_IMAGE_DIMENSION
            or height < MIN_IMAGE_DIMENSION
            or width > MAX_IMAGE_DIMENSION
            or height > MAX_IMAGE_DIMENSION
        ):
            raise PayloadValidationError(
                f"Image dimensions must be between {MIN_IMAGE_DIMENSION}x{MIN_IMAGE_DIMENSION} "
                f"and {MAX_IMAGE_DIMENSION}x{MAX_IMAGE_DIMENSION}",
                400,
            )

        return {
            "format": img_format,
            "width": width,
            "height": height,
            "size_bytes": size_bytes,
        }
    finally:
        _rewind_stream(file)


def basic_image_checks(file) -> Tuple[bool, Optional[str]]:
    """Non-throwing compatibility helper returning (is_valid, reason) and rewinding stream."""
    try:
        validate_image_upload(file)
        return True, None
    except PayloadValidationError as err:
        msg = err.message.lower()
        if err.status_code == 413 or "size" in msg:
            return False, "file_too_large"
        if "dimensions" in msg:
            return False, "invalid_dimensions"
        if "empty" in msg:
            return False, "no_file"
        return False, "invalid_image"
    except Exception:
        return False, "invalid_image"
    finally:
        _rewind_stream(file)
