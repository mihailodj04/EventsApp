package mihailo.djurdjevic.eventsApp;

import org.json.JSONObject;

public class ExclusiveEventFactory {

    public static JSONObject createExclusiveEventRequestBody(String eventName, String eventTime) throws Exception {
        JSONObject requestBody = new JSONObject();

        requestBody.put("name", eventName);
        requestBody.put("description", "Ekskluzivni dogadjaj kreiran automatski iz servisa.");
        requestBody.put("location", "Online");
        requestBody.put("eventTime", eventTime);
        requestBody.put("category", "Concert");
        requestBody.put("promoted", true);
        requestBody.put("capacity", 20);

        return requestBody;
    }

    public static Event createEventFromResponse(JSONObject response, long expiresAt) throws Exception {
        return new Event(
                -1,
                response.getString("_id"),
                response.getString("name"),
                response.optString("description", ""),
                response.getString("location"),
                response.getString("eventTime"),
                response.getString("category"),
                R.drawable.ic_launcher_foreground,
                response.optBoolean("promoted", false),
                response.optInt("capacity", 0),
                response.optInt("numberOfAttendees", 0),
                response.optDouble("avgRating", 0),
                response.optInt("numberOfRatings", 0),
                true,
                expiresAt
        );
    }
}