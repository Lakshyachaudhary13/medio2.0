import { useState } from "react";
import { useListPrescriptions, getListPrescriptionsQueryKey, useGetPrescription, getGetPrescriptionQueryKey } from "@workspace/api-client-react";
import type { Prescription } from "@workspace/api-client-react/src/generated/api.schemas";
import { useAuth } from "@/lib/auth-context";
import PageLayout from "@/components/layout/page-layout";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { FileText, Calendar } from "lucide-react";

function PrescriptionDetail({ id }: { id: number }) {
  const { data } = useGetPrescription(id, { query: { queryKey: getGetPrescriptionQueryKey(id) } });
  if (!data) return <div className="animate-pulse h-40 bg-muted rounded-lg" />;
  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-4 text-sm">
        <div><span className="text-muted-foreground">Patient:</span> <span className="font-medium">{data.patientName}</span></div>
        <div><span className="text-muted-foreground">Doctor:</span> <span className="font-medium">Dr. {data.doctorName}</span></div>
        <div><span className="text-muted-foreground">Date:</span> <span className="font-medium">{new Date(data.createdAt).toLocaleDateString()}</span></div>
        {data.nextVisitDate && <div><span className="text-muted-foreground">Next Visit:</span> <span className="font-medium">{data.nextVisitDate}</span></div>}
      </div>
      <div>
        <p className="text-sm font-medium mb-2">Medicines</p>
        <div className="bg-muted/50 rounded-md p-3 text-sm whitespace-pre-wrap">{data.medicines}</div>
      </div>
      {data.notes && (
        <div>
          <p className="text-sm font-medium mb-2">Notes</p>
          <div className="bg-muted/50 rounded-md p-3 text-sm whitespace-pre-wrap">{data.notes}</div>
        </div>
      )}
    </div>
  );
}

export default function PatientPrescriptions() {
  const { user } = useAuth();
  const [selected, setSelected] = useState<Prescription | null>(null);

  const { data: prescriptions = [], isLoading } = useListPrescriptions(
    { patientId: user?.id },
    { query: { queryKey: getListPrescriptionsQueryKey({ patientId: user?.id }) } }
  );

  return (
    <PageLayout title="My Prescriptions" description="Prescriptions from your doctors">
      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {Array.from({ length: 4 }).map((_, i) => <div key={i} className="h-32 rounded-lg bg-muted animate-pulse" />)}
        </div>
      ) : prescriptions.length === 0 ? (
        <div className="text-center py-16 text-muted-foreground">No prescriptions yet</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {prescriptions.map((p) => (
            <div
              key={p.id}
              className="border border-border rounded-lg p-4 hover:border-primary/40 hover:shadow-sm transition-all cursor-pointer"
              onClick={() => setSelected(p)}
            >
              <div className="flex items-start gap-3 mb-3">
                <div className="p-2 rounded-md bg-primary/10">
                  <FileText className="h-4 w-4 text-primary" />
                </div>
                <div>
                  <p className="font-medium text-sm">Dr. {p.doctorName}</p>
                  <p className="text-xs text-muted-foreground flex items-center gap-1 mt-0.5">
                    <Calendar className="h-3 w-3" />
                    {new Date(p.createdAt).toLocaleDateString()}
                  </p>
                </div>
              </div>
              <p className="text-xs text-muted-foreground line-clamp-2">{p.medicines}</p>
              {p.nextVisitDate && (
                <p className="text-xs text-primary mt-2">Next visit: {p.nextVisitDate}</p>
              )}
              <Button size="sm" variant="outline" className="w-full mt-3">View Details</Button>
            </div>
          ))}
        </div>
      )}

      <Dialog open={!!selected} onOpenChange={(open) => !open && setSelected(null)}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>Prescription Details</DialogTitle>
          </DialogHeader>
          {selected && <PrescriptionDetail id={selected.id} />}
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
