import pandas as pd
from config import DATASET_PATH
from utils.helpers import clean_text, derive_priority_from_row

def complaint_training_data() -> pd.DataFrame:
    df = pd.read_csv(DATASET_PATH)

    df = df.dropna(subset=["text_en", "category_primary"])
    df = df[df["Hindi"].fillna("") != "ERROR"]
    df = df[df["Hinglish"].fillna("") != "ERROR"]

    for col in ["complaint_title", "text_en", "Hindi", "Hinglish", "resolution_status", "location_address"]:
        if col in df.columns:
            df[col] = df[col].fillna("")

    df["combined_text"] = (
        df["complaint_title"].astype(str) + " " +
        df["text_en"].astype(str) + " " +
        df["Hindi"].astype(str) + " " +
        df["Hinglish"].astype(str)
    ).apply(clean_text)

    if "priority" not in df.columns:
        df["priority"] = df.apply(
            lambda row: derive_priority_from_row(
                row.get("resolution_status", ""),
                row.get("combined_text", ""),
                row.get("comment_count", 0)
            ),
            axis=1
        )

    df["category_primary"] = df["category_primary"].astype(str).str.strip()
    df["priority"] = df["priority"].astype(str).str.strip().str.lower()

    return df[[
        "original_id",
        "combined_text",
        "category_primary",
        "priority",
        "resolution_status",
        "comment_count",
        "location_address"
    ]].copy()

# import pandas as pd


# def complaint_training_data() -> pd.DataFrame:
#     rows = [
#         ("Water leakage in the street for 3 days", "water", "high"),
#         ("No water supply in my area since morning", "water", "high"),
#         ("Water pipe broken near main road", "water", "high"),
#         ("Dirty drinking water coming from tap", "water", "high"),
#         ("Street light not working in our lane", "electricity", "medium"),
#         ("Power cut for long hours every night", "electricity", "high"),
#         ("Transformer exploded in our area", "electricity", "high"),
#         ("Electric pole damaged and dangerous", "electricity", "high"),
#         ("Potholes on road causing accidents", "roads", "high"),
#         ("Road surface damaged after rain", "roads", "medium"),
#         ("Bridge repair needed urgently", "roads", "high"),
#         ("Street not cleaned and garbage piled up", "sanitation", "high"),
#         ("Garbage collection not happening", "sanitation", "high"),
#         ("Bad smell and open drain in my area", "sanitation", "high"),
#         ("Drainage blocked and water overflow", "sanitation", "high"),
#         ("No hospital ambulance responded", "health", "high"),
#         ("Medicine shortage in public hospital", "health", "medium"),
#         ("Doctor absent at clinic", "health", "medium"),
#         ("School building roof damaged", "education", "medium"),
#         ("No teacher in class for many days", "education", "medium"),
#         ("Scholarship not credited to account", "education", "medium"),
#         ("Corruption complaint against office staff", "administration", "high"),
#         ("Delay in certificate approval", "administration", "medium"),
#         ("Tax office not responding", "administration", "medium"),
#     ]
#     return pd.DataFrame(rows, columns=["text", "department", "priority"])