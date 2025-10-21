package com.example.lista;
import com.example.lista.AlumnoAsistencia;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AlumnoAsistenciaAdapter extends RecyclerView.Adapter<AlumnoAsistenciaAdapter.ViewHolder> {

    private List<AlumnoAsistencia> lista;

    public AlumnoAsistenciaAdapter(List<AlumnoAsistencia> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alumno_asistencia, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlumnoAsistencia aa = lista.get(position);
        holder.txtNombre.setText(aa.nombre + " (" + aa.identificador + ")");
        holder.chkPresente.setChecked(aa.presente);
        holder.chkAtrasado.setChecked(aa.atrasado);

        holder.chkAtrasado.setEnabled(aa.presente); // solo habilitado si presente es true

        holder.chkPresente.setOnCheckedChangeListener((buttonView, isChecked) -> {
            aa.presente = isChecked;
            // habilitar/deshabilitar atrasado
            holder.chkAtrasado.setEnabled(isChecked);
            if(!isChecked) {
                // si no está presente, atrasado se desmarca
                aa.atrasado = false;
                holder.chkAtrasado.setChecked(false);
            }
        });

        holder.chkAtrasado.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(holder.chkAtrasado.isEnabled()) {
                aa.atrasado = isChecked;
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public List<AlumnoAsistencia> getLista() {
        return lista;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre;
        CheckBox chkPresente, chkAtrasado;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombreAlumno);
            chkPresente = itemView.findViewById(R.id.chkPresente);
            chkAtrasado = itemView.findViewById(R.id.chkAtrasado);
        }
    }
}