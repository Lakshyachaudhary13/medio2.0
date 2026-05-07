import { useState } from "react";
import { useListAppointments, getListAppointmentsQueryKey, useCancelAppointment } from "@workspace/api-client-react";
import { useAuth } from "@/lib/auth-context";
import { useQueryClient } from "@tanstack/react-query";
import PageLayout from "@/components/layout/page-layout";
import { StatusBadge } from "@/components/status-badge";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { useToast } from "@/hooks/use-toast";
import { AlertTriangle } from "lucide-react";

const STATUSES = ["all", "pending", "approved", "completed", "rejected", "cancelled"];

export default function PatientAppointments() {
  const { user } = useAuth();
  const { toast } = useToast();
  const qc = useQueryClient();
  const [status, setStatus] = useState("all");

  const { data: appointments = [], isLoading } = useListAppointments(
    { patientId: user?.id, status: status === "all" ? undefined : status },
    { query: { queryKey: getListAppointmentsQueryKey({ patientId: user?.id, status: status === "all" ? undefined : status }) } }
  );

  const cancelMutation = useCancelAppointment();

  const handleCancel = async (id: number) => {
    if (!confirm("Cancel this appointment?")) return;
    try {
      await cancelMutation.mutateAsync({ id });
      qc.invalidateQueries({ queryKey: getListAppointmentsQueryKey() });
      toast({ title: "Appointment cancelled" });
    } catch (err: any) {
      toast({ variant: "destructive", title: "Error", description: err.message });
    }
  };

  return (
    <PageLayout title="My Appointments" description="Track your appointment history">
      <div className="space-y-4">
        <div className="max-w-xs">
          <Select value={status} onValueChange={setStatus}>
            <SelectTrigger><SelectValue /></SelectTrigger>
            <SelectContent>
              {STATUSES.map(s => <SelectItem key={s} value={s}>{s === "all" ? "All Statuses" : s.charAt(0).toUpperCase() + s.slice(1)}</SelectItem>)}
            </SelectContent>
          </Select>
        </div>

        <div className="border border-border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-muted/50">
              <tr>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Doctor</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Date & Time</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Symptoms</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Status</th>
                <th className="text-right px-4 py-3 font-medium text-muted-foreground">Fee</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                <tr><td colSpan={6} className="text-center py-8 text-muted-foreground">Loading...</td></tr>
              ) : appointments.length === 0 ? (
                <tr><td colSpan={6} className="text-center py-8 text-muted-foreground">No appointments found</td></tr>
              ) : appointments.map((apt) => (
                <tr key={apt.id} className="border-t border-border hover:bg-muted/20">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      {apt.isEmergency && <AlertTriangle className="h-3.5 w-3.5 text-destructive shrink-0" />}
                      <div>
                        <div className="font-medium">Dr. {apt.doctorName}</div>
                        <div className="text-xs text-muted-foreground">{apt.specialization}</div>
                      </div>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">{apt.appointmentDate}<br /><span className="text-xs">{apt.appointmentTime}</span></td>
                  <td className="px-4 py-3 text-muted-foreground max-w-xs truncate">{apt.symptoms ?? "—"}</td>
                  <td className="px-4 py-3"><StatusBadge status={apt.status} /></td>
                  <td className="px-4 py-3 text-right font-medium">${Number(apt.consultationFee).toFixed(2)}</td>
                  <td className="px-4 py-3">
                    {(apt.status === "pending" || apt.status === "approved") && (
                      <Button size="sm" variant="ghost" className="text-destructive hover:text-destructive hover:bg-destructive/10" onClick={() => handleCancel(apt.id)} disabled={cancelMutation.isPending}>
                        Cancel
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </PageLayout>
  );
}
