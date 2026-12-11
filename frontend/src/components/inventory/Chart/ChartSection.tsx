import ChartBox from "./ChartBox"

const ChartSection = () => {
    return (
        <section className="grid gap-4 lg:grid-cols-2">
            <ChartBox title="Equipment Status Overview" />
            <ChartBox title="Fleet Utilization Trend" />
        </section>
    )
}

export default ChartSection