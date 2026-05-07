import { useState } from "react";
import { useLocation } from "wouter";
import {
  useListDoctors, getListDoctorsQueryKey,
  useListSpecializations, getListSpecializationsQueryKey,
  useCreateAppointment,
} from "@workspace/api-client-react";
import type { Doctor } from "@workspace/api-client-react/src/generated/api.schemas";
import { useQueryClient } from "@tanstack/react-query";
import PageLayout from "@/components/layout/page-layout";
import { StatusBadge } from "@/components/status-badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Textarea } from "@/components/ui/textarea";
import { Checkbox } from "@/components/ui/checkbox";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useToast } from "@/hooks/use-toast";
import { Search, Clock } from "lucide-react";

const bookSchema = z.object({
  appointmentDate: z.string().min(1, "Date required"),
  appointmentTime: z.string().min(1, "Time required"),
  symptoms: z.string().optional(),
  isEmergency: z.boolean().default(false),
});
type BookForm = z.infer<typeof bookSchema>;

export default function PatientBook() {
  const [, setLocation] = useLocation();
  const { toast } = useToast();
  const qc = useQueryClient();
  const [search, setSearch] = useState("");
  const [spec, setSpec] = useState("all");
  const [selected, setSelected] = useState<Doctor | null>(null);

  const { data: specializations = [] } = useListSpecializations({ query: { queryKey: getListSpecializationsQueryKey() } });
  const { data: doctors = [], isLoading } = useListDoctors(
    { search: search || undefined, specialization: spec === "all" ? undefined : spec, availability: "Available" },
    { query: { queryKey: getListDoctorsQueryKey({ search: search || undefined, specialization: spec === "all" ? undefined : spec, availability: "Available" }) } }
  );

  const bookMutation = useCreateAppointment();

  const form = useForm<BookForm>({
    resolver: zodResolver(bookSchema),
    defaultValues: { appointmentDate: "", appointmentTime: "", symptoms: "", isEmergency: false },
  });

  const onBook = async (values: BookForm) => {
    if (!selected) return;
    try {
      await bookMutation.mutateAsync({ data: { doctorId: selected.id, ...values } });
      qc.invalidateQueries({ queryKey: getListDoctorsQueryKey() });
      toast({ title: "Appointment booked!", description: "Awaiting doctor approval." });
      setSelected(null);
      form.reset();
      setLocation("/patient/appointments");
    } catch (err: any) {
      toast({ variant: "destructive", title: "Booking Failed", description: err.message });
    }
  };

  const TIME_SLOTS = ["09:00","09:30","10:00","10:30","11:00","11:30","14:00","14:30","15:00","15:30","16:00","16:30"];

  return (
    <PageLayout title="Book Appointment" description="Browse available doctors">
      <div className="space-y-4">
        <div className="flex gap-3">
          <div className="relative flex-1 max-w-sm">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input className="pl-9" placeholder="Search by name..." value={search} onChange={(e) => setSearch(e.target.value)} />
          </div>
          <Select value={spec} onValueChange={setSpec}>
            <SelectTrigger className="w-52"><SelectValue placeholder="All specializations" /></SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Specializations</SelectItem>
              {specializations.map(s => <SelectItem key={s} value={s}>{s}</SelectItem>)}
            </SelectContent>
          </Select>
        </div>

        {isLoading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
            {Array.from({ length: 6 }).map((_, i) => <div key={i} className="h-40 rounded-lg bg-muted animate-pulse" />)}
          </div>
        ) : doctors.length === 0 ? (
          <div className="text-center py-16 text-muted-foreground">No available doctors found</div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
            {doctors.map((doc) => (
              <div key={doc.id} className="border border-border rounded-lg p-4 hover:border-primary/40 hover:shadow-sm transition-all cursor-pointer" onClick={() => { setSelected(doc); form.reset(); }}>
                <div className="flex items-start justify-between mb-3">
                  <div>
                    <h3 className="font-semibold">{doc.fullName}</h3>
                    <p className="text-sm text-muted-foreground">{doc.specialization}</p>
                  </div>
                  <StatusBadge status={doc.availabilityStatus} />
                </div>
                <div className="flex items-center gap-4 text-sm text-muted-foreground">
                  <span>{doc.experience} yrs exp.</span>
                  <span className="font-medium text-foreground">${Number(doc.consultationFee).toFixed(2)}</span>
                </div>
                {doc.qualifications && <p className="text-xs text-muted-foreground mt-2">{doc.qualifications}</p>}
                <Button size="sm" className="w-full mt-3" onClick={(e) => { e.stopPropagation(); setSelected(doc); form.reset(); }}>
                  <Clock className="h-3.5 w-3.5 mr-1.5" />Book Slot
                </Button>
              </div>
            ))}
          </div>
        )}
      </div>

      <Dialog open={!!selected} onOpenChange={(open) => !open && setSelected(null)}>
        <DialogContent className="max-w-md">
          <DialogHeader>
            <DialogTitle>Book with Dr. {selected?.fullName}</DialogTitle>
          </DialogHeader>
          <Form {...form}>
            <form onSubmit={form.handleSubmit(onBook)} className="space-y-4">
              <FormField control={form.control} name="appointmentDate" render={({ field }) => (
                <FormItem><FormLabel>Date</FormLabel><FormControl><Input type="date" min={new Date().toISOString().slice(0,10)} {...field} /></FormControl><FormMessage /></FormItem>
              )} />
              <FormField control={form.control} name="appointmentTime" render={({ field }) => (
                <FormItem>
                  <FormLabel>Time</FormLabel>
                  <Select onValueChange={field.onChange} defaultValue={field.value}>
                    <FormControl><SelectTrigger><SelectValue placeholder="Select a time slot" /></SelectTrigger></FormControl>
                    <SelectContent>
                      {TIME_SLOTS.map(t => <SelectItem key={t} value={t}>{t}</SelectItem>)}
                    </SelectContent>
                  </Select>
                  <FormMessage />
                </FormItem>
              )} />
              <FormField control={form.control} name="symptoms" render={({ field }) => (
                <FormItem><FormLabel>Symptoms (Optional)</FormLabel><FormControl><Textarea placeholder="Describe your symptoms..." rows={3} {...field} /></FormControl><FormMessage /></FormItem>
              )} />
              <FormField control={form.control} name="isEmergency" render={({ field }) => (
                <FormItem className="flex flex-row items-center gap-3 space-y-0 rounded-md border border-border p-3">
                  <FormControl>
                    <Checkbox checked={field.value} onCheckedChange={field.onChange} />
                  </FormControl>
                  <div>
                    <FormLabel className="cursor-pointer">Mark as Emergency</FormLabel>
                    <p className="text-xs text-muted-foreground">Emergency cases get priority scheduling</p>
                  </div>
                </FormItem>
              )} />
              <div className="flex gap-2 justify-end">
                <Button type="button" variant="outline" onClick={() => setSelected(null)}>Cancel</Button>
                <Button type="submit" disabled={bookMutation.isPending}>
                  {bookMutation.isPending ? "Booking..." : "Confirm Booking"}
                </Button>
              </div>
            </form>
          </Form>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
