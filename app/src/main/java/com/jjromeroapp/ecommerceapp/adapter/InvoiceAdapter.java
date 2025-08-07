package com.jjromeroapp.ecommerceapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.Invoice;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Adaptador para RecyclerView que muestra la lista de facturas del usuario
public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    private List<Invoice> invoiceList; // Lista de facturas a mostrar

    // Constructor: inicializa el adaptador con la lista de facturas
    public InvoiceAdapter(List<Invoice> invoiceList) {
        this.invoiceList = invoiceList;
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem de factura
    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_invoice, parent, false);
        return new InvoiceViewHolder(view);
    }

    // Asocia los datos de la factura con los elementos visuales del ítem y formatea la fecha si es necesario
    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        Invoice invoice = invoiceList.get(position);

        // Muestra un número correlativo de factura (empieza en 1)
        holder.tvInvoiceId.setText("Factura #" + (position + 1));
        // Si quieres mostrar el ID global de la factura, descomenta la siguiente línea:
        // holder.tvInvoiceId.setText("Factura #" + (position + 1) + " (ID global: " + invoice.getId() + ")");

        // Formatea la fecha si es un timestamp, si no, muestra el valor original
        String dateString = invoice.getDate();
        String formattedDate = dateString;
        try {
            long timestamp = Long.parseLong(dateString);
            Date date = new Date(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            formattedDate = sdf.format(date);
        } catch (Exception e) {
            // Si no es un timestamp, se mantiene el valor original
        }
        holder.tvDate.setText("Fecha: " + formattedDate);

        // Muestra el importe total de la factura
        holder.tvAmount.setText("Total: " + String.format("%.2f €", invoice.getAmount()));

        // Si tienes estado en la factura, descomenta y usa el campo correspondiente:
        // holder.tvStatus.setText("Estado: " + invoice.getStatus());
    }

    // Devuelve el número total de facturas en la lista
    @Override
    public int getItemCount() {
        return invoiceList.size();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem de factura
    static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView tvInvoiceId, tvDate, tvAmount, tvStatus;

        public InvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvInvoiceId = itemView.findViewById(R.id.tv_invoice_id);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}
