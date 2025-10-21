package com.example.lista;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import android.widget.CheckBox;
import android.widget.TextView;

import java.util.ArrayList;

public class AsistenciaAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<AlumnoAsistencia> lista;

    public AsistenciaAdapter(Context context, ArrayList<AlumnoAsistencia> lista) {
        this.context = context;
        this.lista = lista;
    }

    @Override
    public int getCount() {
        return lista.size();
    }

    @Override
    public AlumnoAsistencia getItem(int position) {
        return lista.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public ArrayList<AlumnoAsistencia> getLista() {
        return lista;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        final AlumnoAsistencia aa = getItem(position);

        if(convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_alumno_asistencia, parent, false);
            holder = new ViewHolder();
            holder.txtNombreAlumno = convertView.findViewById(R.id.txtNombreAlumno);
            holder.chkPresente = convertView.findViewById(R.id.chkPresente);
            holder.chkAtrasado = convertView.findViewById(R.id.chkAtrasado);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.chkPresente.setOnCheckedChangeListener(null);
        holder.chkAtrasado.setOnCheckedChangeListener(null);

        holder.txtNombreAlumno.setText(aa.nombre + " (" + aa.identificador + ")");
        holder.chkPresente.setChecked(aa.presente);
        holder.chkAtrasado.setChecked(aa.atrasado);

        holder.chkAtrasado.setEnabled(aa.presente);

        holder.chkPresente.setOnCheckedChangeListener((buttonView, isChecked) -> {
            aa.presente = isChecked;
            if(!isChecked) {
                aa.atrasado = false;
                holder.chkAtrasado.setChecked(false);
                holder.chkAtrasado.setEnabled(false);
            } else {
                holder.chkAtrasado.setEnabled(true);
            }
        });

        holder.chkAtrasado.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(holder.chkAtrasado.isEnabled()) {
                aa.atrasado = isChecked;
            }
        });

        return convertView;
    }

    static class ViewHolder {
        TextView txtNombreAlumno;
        CheckBox chkPresente;
        CheckBox chkAtrasado;
    }
}
