import axios from "axios";
import { toast } from "sonner";
import Cookies from "universal-cookie";

export const handleApiError = (error: unknown): never => {
  const cookies = new Cookies();
  if (axios.isAxiosError(error)) {
    const status = error.response?.status;
    if (status === 401 || status === 403) {
      const isOnLoginPage = window.location.pathname.includes("loginandsignup");
      if (!isOnLoginPage) {
        cookies.remove("token", { path: "/" });
        cookies.remove("role", { path: "/" });
        toast.error("Session expired. Please log in again.");
        window.location.href = "/loginandsignup/login";
      }
      throw new Error(error.response?.data || "Unauthorized");
    }
    const message = typeof error.response?.data === "string"
      ? error.response.data
      : error.message || "An unexpected error occurred";
    toast.error(message);
    throw new Error(message);
  }
  throw new Error("An unexpected error occurred");
};
  