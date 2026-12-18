type Props = {
  fullScreen?: boolean // true = covers the whole screen, false = fits inside its parent
  text?: string
}

const LoadingScreen = ({ fullScreen = true, text = "Loading..." }: Props) => (
  <div
    role="status"
    aria-live="polite"
    className={
      fullScreen
        // z-[100] is above the sidebar/bottom bar (z-40) and the modals (z-50)
        ? "fixed inset-0 z-100 flex flex-col items-center justify-center gap-4 bg-slate-100"
        : "flex flex-col items-center justify-center gap-3 rounded-2xl bg-white p-8 shadow-sm ring-1 ring-slate-200"
    }
  >
    {/* {fullScreen && (
      <div className="text-xl font-semibold tracking-wide text-slate-800">EQUIPSYNC</div>
    )} */}

    {/* spinner: grey ring with one blue edge that rotates */}
    <div className="h-10 w-10 animate-spin rounded-full border-4 border-slate-200 border-t-blue-500" />

    <p className="text-sm text-slate-500">{text}</p>
  </div>
)

export default LoadingScreen