// Mirrors com.quantifeel.common.ApiError — the consistent error envelope the
// backend returns for every handled exception (no raw stack traces).

export interface ApiFieldError {
  field: string;
  message: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors: ApiFieldError[];
}
