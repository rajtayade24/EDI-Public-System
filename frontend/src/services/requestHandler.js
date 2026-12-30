import { extractError } from "@/utils/extractError";

export const handleRequest = async (request) => {
  try {
    const { data } = await request();
    console.log(data);
    return data;
  } catch (err) {
    throw new Error(extractError(err));
  }
};