import type { ReactNode } from "react";

type Column<T> = {
  key: keyof T & string;
  header: string;
  render?: (row: T) => ReactNode; // optional custom cell, e.g. status dot
};


export type{Column}