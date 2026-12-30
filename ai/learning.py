import pandas as pd

path = r"C:\Users\rajta\OneDrive\Desktop\My_Workspace\EDI\ai\dataset\raw\complaints.csv"

df = pd.read_csv(path)

print("Dataset Loaded Successfully")
print("Shape:", df.shape)

print("\nColumns:")
print(df.columns)

print("\nFirst 5 Rows:")
print(df.head())