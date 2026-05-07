import { useState } from "react";
import { useListPatients, getListPatientsQueryKey } from "@workspace/api-client-react";
import PageLayout from "@/components/layout/page-layout";
import { Input } from "@/components/ui/input";
import { Search } from "lucide-react";

export default function AdminPatients() {
  const [search, setSearch] = useState("");

  const { data: patients = [], isLoading } = useListPatients(
    { search: search || undefined },
    { query: { queryKey: getListPatientsQueryKey({ search: search || undefined }) } }
  );

  return (
    <PageLayout title="Patients" description="All registered patients">
      <div className="space-y-4">
        <div className="relative max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input className="pl-9" placeholder="Search patients..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>

        <div className="border border-border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-muted/50">
              <tr>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Name</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Contact</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Age / Gender</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Blood Group</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Registered</th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                <tr><td colSpan={5} className="text-center py-8 text-muted-foreground">Loading...</td></tr>
              ) : patients.length === 0 ? (
                <tr><td colSpan={5} className="text-center py-8 text-muted-foreground">No patients found</td></tr>
              ) : patients.map((p) => (
                <tr key={p.id} className="border-t border-border hover:bg-muted/20 transition-colors">
                  <td className="px-4 py-3">
                    <div className="font-medium">{p.fullName}</div>
                    <div className="text-xs text-muted-foreground">{p.email}</div>
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">{p.phone}</td>
                  <td className="px-4 py-3">{p.age} / {p.gender}</td>
                  <td className="px-4 py-3">{p.bloodGroup ?? <span className="text-muted-foreground">—</span>}</td>
                  <td className="px-4 py-3 text-muted-foreground text-xs">{p.createdAt ? new Date(p.createdAt).toLocaleDateString() : "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </PageLayout>
  );
}
