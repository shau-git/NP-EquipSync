import { type TypedUseSelectorHook, useDispatch, useSelector } from 'react-redux';
import type {RootState, AppDispatch} from "./store"

// Create the typed useSelector hook
export const useAppSelector: TypedUseSelectorHook<RootState> = useSelector;

// Optional: You can do the same for useDispatch so you don't have to type it either
export const useAppDispatch = () => useDispatch<AppDispatch>();