import { useState } from "react";
import {
  useListDoctors, getListDoctorsQueryKey,
  useCreateDoctor, useUpdateDoctor, useDeleteDoctor,
} from "@workspace/api-client-react";
import type { Doctor } from "@workspace/api-client-react/src/generated/api.schemas";
import { useQueryClient } from "@tanstack/react-query";
import PageLayout from "@/components/layout/page-layout";
import { StatusBadge } from "@/components/status-badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useToast } from "@/hooks/use-toast";
import { Plus, Pencil, Trash2, Search } from "lucide-react";

const doctorSchema = z.object({
  fullName: z.string().min(2),
  email: z.string().email(),
  phone: z.string().min(6),
  specialization: z.string().min(2),
  experience: z.coerce.number().int().min(0),
  consultationFee: z.coerce.number().min(0),
  qualifications: z.string().optional(),
  availabilityStatus: z.enum(["Available", "Unavailable", "On Leave"]).optional(),
});
type DoctorForm = z.infer<typeof doctorSchema>;

export default function AdminDoctors() {
  const [search, setSearch] = useState("");
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editing, setEditing] = useState<Doctor | null>(null);
  const { toast } = useToast();
  const qc = useQueryClient();

  const { data: doctors = [], isLoading } = useListDoctors(
    { search: search || undefined },
    { query: { queryKey: getListDoctorsQueryKey({ search: search || undefined }) } }
  );
  const createMutation = useCreateDoctor();
  const updateMutation = useUpdateDoctor();
  const deleteMutation = useDeleteDoctor();

  const form = useForm<DoctorForm>({
    resolver: zodResolver(doctorSchema),
    defaultValues: { fullName: "", email: "", phone: "", specialization: "", experience: 0, consultationFee: 0, qualifications: "" },
  });

  const openCreate = () => {
    setEditing(null);
    form.reset({ fullName: "", email: "", phone: "", specialization: "", experience: 0, consultationFee: 0, qualifications: "" });
    setDialogOpen(true);
  };

  const openEdit = (doc: Doctor) => {
    setEditing(doc);
    form.reset({
      fullName: doc.fullName,
      email: doc.email,
      phone: doc.phone,
      specialization: doc.specialization,
      experience: doc.experience,
      consultationFee: doc.consultationFee,
      qualifications: doc.qualifications ?? "",
      availabilityStatus: doc.availabilityStatus,
    });
    setDialogOpen(true);
  };

  const onSubmit = async (values: DoctorForm) => {
    try {
      if (editing) {
        await updateMutation.mutateAsync({ id: editing.id, data: values });
        toast({ title: "Doctor updated" });
      } else {
        await createMutation.mutateAsync({ data: values });
        toast({ title: "Doctor added", description: "Default password: Doctor@123" });
      }
      qc.invalidateQueries({ queryKey: getListDoctorsQueryKey() });
      setDialogOpen(false);
    } catch (err: any) {
      toast({ variant: "destructive", title: "Error", description: err.message });
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm("Delete this doctor?")) return;
    try {
      await deleteMutation.mutateAsync({ id });
      qc.invalidateQueries({ queryKey: getListDoctorsQueryKey() });
      toast({ title: "Doctor deleted" });
    } catch (err: any) {
      toast({ variant: "destructive", title: "Error", description: err.message });
    }
  };

  return (
    <PageLayout
      title="Manage Doctors"
      description="Add, edit, and remove doctors"
      actions={<Button onClick={openCreate}><Plus className="h-4 w-4 mr-2" />Add Doctor</Button>}
    >
      <div className="space-y-4">
        <div className="relative max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input className="pl-9" placeholder="Search doctors..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>

        <div className="border border-border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-muted/50">
              <tr>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Name</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Specialization</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Experience</th>
                <th className="text-right px-4 py-3 font-medium text-muted-foreground">Fee</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Status</th>
                <th className="text-right px-4 py-3 font-medium text-muted-foreground">Actions</th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                <tr><td colSpan={6} className="text-center py-8 text-muted-foreground">Loading...</td></tr>
              ) : doctors.length === 0 ? (
                <tr><td colSpan={6} className="text-center py-8 text-muted-foreground">No doctors found</td></tr>
              ) : doctors.map((doc) => (
                <tr key={doc.id} className="border-t border-border hover:bg-muted/20 transition-colors">
                  <td className="px-4 py-3">
                    <div className="font-medium">{doc.fullName}</div>
                    <div className="text-xs text-muted-foreground">{doc.email}</div>
                  </td>
                  <td className="px-4 py-3">{doc.specialization}</td>
                  <td className="px-4 py-3">{doc.experience} yrs</td>
                  <td className="px-4 py-3 text-right">${Number(doc.consultationFee).toFixed(2)}</td>
                  <td className="px-4 py-3"><StatusBadge status={doc.availabilityStatus} /></td>
                  <td className="px-4 py-3">
                    <div className="flex items-center justify-end gap-2">
                      <Button variant="ghost" size="sm" onClick={() => openEdit(doc)}><Pencil className="h-4 w-4" /></Button>
                      <Button variant="ghost" size="sm" className="text-destructive hover:text-destructive" onClick={() => handleDelete(doc.id)} disabled={deleteMutation.isPending}><Trash2 className="h-4 w-4" /></Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <Dialog open={dialogOpen} onOpenChange={setDialogOpen}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>{editing ? "Edit Doctor" : "Add Doctor"}</DialogTitle>
          </DialogHeader>
          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <FormField control={form.control} name="fullName" render={({ field }) => (
                  <FormItem className="col-span-2"><FormLabel>Full Name</FormLabel><FormControl><Input {...field} /></FormControl><FormMessage /></FormItem>
                )} />
                {!editing && (
                  <FormField control={form.control} name="email" render={({ field }) => (
                    <FormItem className="col-span-2"><FormLabel>Email</FormLabel><FormControl><Input type="email" {...field} /></FormControl><FormMessage /></FormItem>
                  )} />
                )}
                <FormField control={form.control} name="phone" render={({ field }) => (
                  <FormItem><FormLabel>Phone</FormLabel><FormControl><Input {...field} /></FormControl><FormMessage /></FormItem>
                )} />
                <FormField control={form.control} name="specialization" render={({ field }) => (
                  <FormItem><FormLabel>Specialization</FormLabel><FormControl><Input {...field} /></FormControl><FormMessage /></FormItem>
                )} />
                <FormField control={form.control} name="experience" render={({ field }) => (
                  <FormItem><FormLabel>Experience (yrs)</FormLabel><FormControl><Input type="number" {...field} /></FormControl><FormMessage /></FormItem>
                )} />
                <FormField control={form.control} name="consultationFee" render={({ field }) => (
                  <FormItem><FormLabel>Fee ($)</FormLabel><FormControl><Input type="number" step="0.01" {...field} /></FormControl><FormMessage /></FormItem>
                )} />
                {editing && (
                  <FormField control={form.control} name="availabilityStatus" render={({ field }) => (
                    <FormItem className="col-span-2"><FormLabel>Availability</FormLabel>
                      <Select onValueChange={field.onChange} defaultValue={field.value}>
                        <FormControl><SelectTrigger><SelectValue /></SelectTrigger></FormControl>
                        <SelectContent>
                          <SelectItem value="Available">Available</SelectItem>
                          <SelectItem value="Unavailable">Unavailable</SelectItem>
                          <SelectItem value="On Leave">On Leave</SelectItem>
                        </SelectContent>
                      </Select>
                      <FormMessage />
                    </FormItem>
                  )} />
                )}
                <FormField control={form.control} name="qualifications" render={({ field }) => (
                  <FormItem className="col-span-2"><FormLabel>Qualifications</FormLabel><FormControl><Input placeholder="MBBS, MD..." {...field} /></FormControl><FormMessage /></FormItem>
                )} />
              </div>
              <div className="flex gap-2 justify-end">
                <Button type="button" variant="outline" onClick={() => setDialogOpen(false)}>Cancel</Button>
                <Button type="submit" disabled={createMutation.isPending || updateMutation.isPending}>
                  {(createMutation.isPending || updateMutation.isPending) ? "Saving..." : "Save"}
                </Button>
              </div>
            </form>
          </Form>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
