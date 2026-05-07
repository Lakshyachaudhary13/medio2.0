import { Badge } from "@/components/ui/badge";
import { cn } from "@/lib/utils";

const STATUS_STYLES: Record<string, string> = {
  pending: "bg-yellow-100 text-yellow-800 border-yellow-200",
  approved: "bg-green-100 text-green-800 border-green-200",
  rejected: "bg-red-100 text-red-800 border-red-200",
  completed: "bg-blue-100 text-blue-800 border-blue-200",
  cancelled: "bg-gray-100 text-gray-700 border-gray-200",
  Available: "bg-green-100 text-green-800 border-green-200",
  Unavailable: "bg-red-100 text-red-800 border-red-200",
  "On Leave": "bg-orange-100 text-orange-800 border-orange-200",
};

export function StatusBadge({ status }: { status: string }) {
  return (
    <Badge
      variant="outline"
      className={cn("capitalize font-medium", STATUS_STYLES[status] ?? "bg-muted text-muted-foreground")}
    >
      {status}
    </Badge>
  );
}
