import { useState } from "react";
import {
  useListAppointments, getListAppointmentsQueryKey,
  useUpdateAppointmentStatus,
  useCreatePrescription,
} from "@workspace/api-client-react";
import type { Appointment } from "@workspace/api-client-react/src/generated/api.schemas";
import { useQueryClient } from "@tanstack/react-query";
import { useAuth } from "@/lib/auth-context";
import PageLayout from "@/components/layout/page-layout";
import { StatusBadge } from "@/components/status-badge";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useToast } from "@/hooks/use-toast";
import { AlertTriangle, FileText } from "lucide-react";

const prescrSchema = z.object({
  medicines: z.string().min(1, "Medicines are required"),
  notes: z.string().optional(),
  nextVisitDate: z.string().optional(),
});
type PrescrForm = z.infer<typeof prescrSchema>;

export default function DoctorAppointments() {
  const { user } = useAuth();
  const { toast } = useToast();
  const qc = useQueryClient();
  const [status, setStatus] = useState("all");
  const [prescrApt, setPrescrApt] = useState<Appointment | null>(null);

  const { data: appointments = [], isLoading } = useListAppointments(
    { doctorId: user?.id, status: status === "all" ? undefined : status },
    { query: { queryKey: getListAppointmentsQueryKey({ doctorId: user?.id, status: status === "all" ? undefined : status }) } }
  );

  const statusMutation = useUpdateAppointmentStatus();
  const prescrMutation = useCreatePrescription();

  const form = useForm<PrescrForm>({
    resolver: zodResolver(prescrSchema),
    defaultValues: { medicines: "", notes: "", nextVisitDate: "" },
  });

  const updateStatus = async (id: number, newStatus: string) => {
    try {
      await statusMutation.mutateAsync({ id, data: { status: newStatus as "approved" | "rejected" | "completed" | "cancelled" } });
      qc.invalidateQueries({ queryKey: getListAppointmentsQueryKey() });
      toast({ title: `Appointment ${newStatus}` });
    } catch (err: any) {
      toast({ variant: "destructive", title: "Error", description: err.message });
    }
  };

  const submitPrescription = async (values: PrescrForm) => {
    if (!prescrApt) return;
    try {
      await prescrMutation.mutateAsync({ data: { appointmentId: prescrApt.id, ...values } });
      toast({ title: "Prescription created" });
      setPrescrApt(null);
      form.reset();
    } catch (err: any) {
      toast({ variant: "destructive", title: "Error", description: err.message });
    }
  };

  const STATUSES = ["all", "pending", "approved", "completed", "rejected", "cancelled"];

  return (
    <PageLayout title="Appointments" description="Review and manage your appointments">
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
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Patient</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Date & Time</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Symptoms</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Status</th>
                <th className="text-right px-4 py-3 font-medium text-muted-foreground">Actions</th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                <tr><td colSpan={5} className="text-center py-8 text-muted-foreground">Loading...</td></tr>
              ) : appointments.length === 0 ? (
                <tr><td colSpan={5} className="text-center py-8 text-muted-foreground">No appointments found</td></tr>
              ) : appointments.map((apt) => (
                <tr key={apt.id} className="border-t border-border hover:bg-muted/20">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      {apt.isEmergency && <AlertTriangle className="h-3.5 w-3.5 text-destructive shrink-0" />}
                      <span className="font-medium">{apt.patientName}</span>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">{apt.appointmentDate}<br /><span className="text-xs">{apt.appointmentTime}</span></td>
                  <td className="px-4 py-3 text-muted-foreground max-w-xs truncate">{apt.symptoms ?? "—"}</td>
                  <td className="px-4 py-3"><StatusBadge status={apt.status} /></td>
                  <td className="px-4 py-3">
                    <div className="flex items-center justify-end gap-2">
                      {apt.status === "pending" && (
                        <>
                          <Button size="sm" variant="outline" className="text-green-700 border-green-200 hover:bg-green-50" onClick={() => updateStatus(apt.id, "approved")}>Approve</Button>
                          <Button size="sm" variant="outline" className="text-destructive border-red-200 hover:bg-red-50" onClick={() => updateStatus(apt.id, "rejected")}>Reject</Button>
                        </>
                      )}
                      {apt.status === "approved" && (
                        <Button size="sm" variant="outline" onClick={() => updateStatus(apt.id, "completed")}>Complete</Button>
                      )}
                      {apt.status === "completed" && (
                        <Button size="sm" variant="ghost" onClick={() => { setPrescrApt(apt); form.reset(); }}>
                          <FileText className="h-4 w-4 mr-1" /> Prescribe
                        </Button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <Dialog open={!!prescrApt} onOpenChange={(open) => !open && setPrescrApt(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Write Prescription — {prescrApt?.patientName}</DialogTitle>
          </DialogHeader>
          <Form {...form}>
            <form onSubmit={form.handleSubmit(submitPrescription)} className="space-y-4">
              <FormField control={form.control} name="medicines" render={({ field }) => (
                <FormItem><FormLabel>Medicines</FormLabel><FormControl><Textarea placeholder="List medications, dosage, frequency..." rows={4} {...field} /></FormControl><FormMessage /></FormItem>
              )} />
              <FormField control={form.control} name="notes" render={({ field }) => (
                <FormItem><FormLabel>Notes (Optional)</FormLabel><FormControl><Textarea placeholder="Additional instructions..." rows={2} {...field} /></FormControl><FormMessage /></FormItem>
              )} />
              <FormField control={form.control} name="nextVisitDate" render={({ field }) => (
                <FormItem><FormLabel>Next Visit (Optional)</FormLabel><FormControl><Input type="date" {...field} /></FormControl><FormMessage /></FormItem>
              )} />
              <div className="flex gap-2 justify-end">
                <Button type="button" variant="outline" onClick={() => setPrescrApt(null)}>Cancel</Button>
                <Button type="submit" disabled={prescrMutation.isPending}>
                  {prescrMutation.isPending ? "Saving..." : "Save Prescription"}
                </Button>
              </div>
            </form>
          </Form>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
