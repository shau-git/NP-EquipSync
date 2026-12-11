import {Boxes, Wrench, CheckCircle2, AlertTriangle} from "lucide-react"
import StatCard from "./StatCard"

const SummarySection = () => {
    return (
        <section className="grid grid-cols-2 gap-4 xl:grid-cols-4">
            <StatCard value={115} label="Total Equipments" icon={Boxes} color="bg-blue-500" />
            <StatCard value={45} label="Under Maintenance" icon={Wrench} color="bg-orange-500" />
            <StatCard value={180} label="Available" icon={CheckCircle2} color="bg-green-500" />
            <StatCard value={12} label="Low Battery / Fault" icon={AlertTriangle} color="bg-red-500" />
        </section>
    )
}

export default SummarySection