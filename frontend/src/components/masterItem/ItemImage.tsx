import { useState } from "react"
import { ImageOff } from "lucide-react"

const ItemImage = ({ src, alt }: { src: string | null; alt: string }) => {
  const [failed, setFailed] = useState(false)

    if (!src || failed) {
        return (
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-slate-100 text-slate-400">
                <ImageOff size={16} />
            </div>
        )
    }

    return (
        <img
            src={src}
            alt={alt}
            loading="lazy"
            onError={() => setFailed(true)}
            className="h-10 w-10 rounded-lg object-cover ring-1 ring-slate-200"
        />
    )
}

export default ItemImage