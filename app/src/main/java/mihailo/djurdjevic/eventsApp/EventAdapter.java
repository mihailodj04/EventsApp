package mihailo.djurdjevic.eventsApp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class EventAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Event> events;

    public EventAdapter(Context context, ArrayList<Event> events) {
        this.context = context;
        this.events = events;
    }

    @Override
    public int getCount() {
        return events.size();
    }

    @Override
    public Object getItem(int position) {
        return events.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setEvents(ArrayList<Event> newEvents) {
        events = newEvents;
        notifyDataSetChanged();
    }

    public void clearEvents() {
        events.clear();
        notifyDataSetChanged();
    }

    private static class ViewHolder {

        ImageView imgEvent;
        TextView txtName;
        TextView txtCategory;
        TextView txtLocationDate;
        TextView txtFeatured;
        TextView txtFreePlaces;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {

            LayoutInflater inflater = LayoutInflater.from(context);

            convertView = inflater.inflate(R.layout.event_item, parent, false);

            holder = new ViewHolder();

            holder.imgEvent = convertView.findViewById(R.id.imgEvent);
            holder.txtName = convertView.findViewById(R.id.txtName);
            holder.txtCategory = convertView.findViewById(R.id.txtCategory);
            holder.txtLocationDate = convertView.findViewById(R.id.txtLocationDate);
            holder.txtFeatured = convertView.findViewById(R.id.txtFeatured);
            holder.txtFreePlaces = convertView.findViewById(R.id.txtFreePlaces);

            convertView.setTag(holder);

        } else {

            holder = (ViewHolder) convertView.getTag();
        }

        Event event = events.get(position);

        holder.imgEvent.setImageResource(event.getImageResId());

        holder.txtName.setText(event.getName());

        holder.txtCategory.setText(event.getCategory());

        holder.txtLocationDate.setText(
                event.getLocation() + " | " + event.getDateTime()
        );

        if (event.isPromoted()) {

            holder.txtFeatured.setVisibility(View.VISIBLE);

            holder.txtFreePlaces.setVisibility(View.VISIBLE);

            holder.txtFreePlaces.setText(
                    "Slobodnih mesta: "
                            + event.getFreePlaces()
                            + "/"
                            + event.getCapacity()
            );

        } else {

            holder.txtFeatured.setVisibility(View.GONE);

            holder.txtFreePlaces.setVisibility(View.GONE);
        }

        return convertView;
    }
}