import { useEffect, useMemo, useRef } from "react"
import { ImagePlus, X } from "lucide-react"
import { toast } from "react-toastify"

const MAX_MB = 2 

type Props = {
  file: File | null                 // newly chosen file
  onChange: (f: File | null) => void
  currentUrl?: string | null        // the saved image when editing
}


const ImagePicker = ({ file, onChange, currentUrl  }: Props) => {
    const inputRef = useRef<HTMLInputElement>(null)

    // temporary local URL for the preview
    const preview = useMemo(() => (file ? URL.createObjectURL(file) : null), [file])
    // free the URL when the file changes or the modal closes
    useEffect(() => () => { if (preview) URL.revokeObjectURL(preview) }, [preview])

    const pick = (f: File | undefined) => {
        if (!f) return
        if (!f.type.startsWith("image/")) return toast.error("Please choose an image file")
        if (f.size > MAX_MB * 1024 * 1024) return toast.error(`Image must be under ${MAX_MB} MB`)
        onChange(f)
    }


    // a new file wins over the saved image
    const shown = preview ?? currentUrl ?? null

    return (
        <div>
            <span className="mb-1 block text-xs font-semibold uppercase tracking-wide text-slate-500">
                Image (optional)
            </span>

            {shown ? (
                <div className="flex items-end gap-3">
                    <div className="relative inline-block">
                        <img src={shown} alt="Preview" className="h-28 w-28 rounded-xl object-cover ring-1 ring-slate-200" />
                        {/* X only for a newly chosen file: it goes back to the saved image (or none) */}
                        {preview && (
                        <button
                            type="button"
                            aria-label="Discard new image"
                            onClick={() => {
                                onChange(null)
                                if (inputRef.current) inputRef.current.value = "" // allow picking the same file again
                            }}
                            className="absolute -right-2 -top-2 rounded-full bg-slate-800 p-1 text-white shadow hover:bg-slate-700"
                        >
                            <X size={14} />
                        </button>
                        )}
                    </div>
                    <button
                        type="button"
                        onClick={() => inputRef.current?.click()}
                        className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-100"
                    >
                        Change image
                    </button>
                </div>
            ) : (
                <button
                    type="button"
                    onClick={() => inputRef.current?.click()}
                    className="flex h-28 w-full items-center justify-center gap-2 rounded-xl border-2 border-dashed border-slate-300 text-sm text-slate-500 hover:bg-slate-50"
                >
                    <ImagePlus size={18} /> Choose image
                </button>
            )}

            <input ref={inputRef} type="file" accept="image/*" hidden onChange={(e) => pick(e.target.files?.[0])} />
        </div>
    )
}

export default ImagePicker