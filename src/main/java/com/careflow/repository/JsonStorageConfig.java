package com.careflow.repository;

import com.careflow.model.*;
import com.careflow.pattern.state.*;
import com.google.gson.*;
import com.google.gson.reflect.*;
import com.google.gson.stream.*;
import java.io.*;
import java.time.*;
import java.util.*;

final class JsonStorageConfig {
    private static final Gson SHARED_GSON = buildGson();

    private JsonStorageConfig() {
    }

    static Gson getGson() {
        return SHARED_GSON;
    }

    private static Gson buildGson() {
        PolymorphicTypeAdapterFactory<User> userAdapter = new PolymorphicTypeAdapterFactory<>(User.class, "@type")
                .registerSubtype(Administrator.class, "Administrator")
                .registerSubtype(Receptionist.class, "Receptionist")
                .registerSubtype(Doctor.class, "Doctor")
                .registerSubtype(Pharmacist.class, "Pharmacist")
                .registerSubtype(Accountant.class, "Accountant");

        PolymorphicTypeAdapterFactory<AppointmentState> stateAdapter =
                new PolymorphicTypeAdapterFactory<>(AppointmentState.class, "@type")
                        .registerSubtype(BookedState.class, "BookedState")
                        .registerSubtype(CheckedInState.class, "CheckedInState")
                        .registerSubtype(InProgressState.class, "InProgressState")
                        .registerSubtype(CompletedState.class, "CompletedState")
                        .registerSubtype(CancelledState.class, "CancelledState")
                        .registerSubtype(NoShowState.class, "NoShowState");

        return new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .registerTypeAdapterFactory(userAdapter)
                .registerTypeAdapterFactory(stateAdapter)
                .create();
    }

    private static final class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }
            out.value(value.toString());
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return LocalDate.parse(in.nextString());
        }
    }

    private static final class LocalTimeAdapter extends TypeAdapter<LocalTime> {
        @Override
        public void write(JsonWriter out, LocalTime value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }
            out.value(value.toString());
        }

        @Override
        public LocalTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return LocalTime.parse(in.nextString());
        }
    }

    private static final class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }
            out.value(value.toString());
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return LocalDateTime.parse(in.nextString());
        }
    }

    private static final class PolymorphicTypeAdapterFactory<T> implements TypeAdapterFactory {
        private final Class<T> baseType;
        private final String typeFieldName;
        private final Map<String, Class<? extends T>> labelToSubtype = new LinkedHashMap<>();
        private final Map<Class<? extends T>, String> subtypeToLabel = new LinkedHashMap<>();

        PolymorphicTypeAdapterFactory(Class<T> baseType, String typeFieldName) {
            this.baseType = baseType;
            this.typeFieldName = typeFieldName;
        }

        PolymorphicTypeAdapterFactory<T> registerSubtype(Class<? extends T> subtype, String label) {
            labelToSubtype.put(label, subtype);
            subtypeToLabel.put(subtype, label);
            return this;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <R> TypeAdapter<R> create(Gson gson, TypeToken<R> type) {
            if (!baseType.isAssignableFrom(type.getRawType())) {
                return null;
            }

            TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
            Map<String, TypeAdapter<?>> labelToDelegate = new LinkedHashMap<>();
            Map<Class<?>, TypeAdapter<?>> subtypeToDelegate = new LinkedHashMap<>();

            for (Map.Entry<String, Class<? extends T>> entry : labelToSubtype.entrySet()) {
                TypeAdapter<?> delegate = gson.getDelegateAdapter(this, TypeToken.get(entry.getValue()));
                labelToDelegate.put(entry.getKey(), delegate);
                subtypeToDelegate.put(entry.getValue(), delegate);
            }

            TypeAdapter<R> exactTypeDelegate = (TypeAdapter<R>) subtypeToDelegate.get(type.getRawType());

            return new TypeAdapter<>() {
                @Override
                public void write(JsonWriter out, R value) throws IOException {
                    if (value == null) {
                        out.nullValue();
                        return;
                    }
                    Class<?> srcType = value.getClass();
                    String label = subtypeToLabel.get(srcType);
                    TypeAdapter<R> delegate = (TypeAdapter<R>) subtypeToDelegate.get(srcType);
                    if (label == null || delegate == null) {
                        throw new JsonParseException("Unregistered subtype for " + baseType.getSimpleName() + ": " + srcType.getName());
                    }

                    JsonObject jsonObject = delegate.toJsonTree(value).getAsJsonObject();
                    JsonObject tagged = new JsonObject();
                    tagged.addProperty(typeFieldName, label);
                    for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                        tagged.add(entry.getKey(), entry.getValue());
                    }
                    elementAdapter.write(out, tagged);
                }

                @Override
                public R read(JsonReader in) throws IOException {
                    JsonElement element = elementAdapter.read(in);
                    if (element == null || element.isJsonNull()) {
                        return null;
                    }
                    if (!element.isJsonObject()) {
                        throw new JsonParseException("Expected JSON object for " + baseType.getSimpleName());
                    }
                    JsonObject jsonObject = element.getAsJsonObject();
                    JsonElement labelElement = jsonObject.get(typeFieldName);
                    if (labelElement == null || !labelElement.isJsonPrimitive()) {
                        if (exactTypeDelegate != null) {
                            return exactTypeDelegate.fromJsonTree(jsonObject);
                        }
                        throw new JsonParseException("Missing type discriminator '" + typeFieldName + "' for " + baseType.getSimpleName());
                    }
                    String label = labelElement.getAsString();
                    TypeAdapter<R> delegate = (TypeAdapter<R>) labelToDelegate.get(label);
                    if (delegate == null) {
                        throw new JsonParseException("Unknown subtype label '" + label + "' for " + baseType.getSimpleName());
                    }
                    return delegate.fromJsonTree(jsonObject);
                }
            };
        }
    }
}
