package com.safaricom.mxl.sdk.otel

import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.model.data.TraceContext
import io.opentelemetry.api.OpenTelemetry
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.api.trace.Tracer
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator
import io.opentelemetry.context.propagation.ContextPropagators
import io.opentelemetry.sdk.OpenTelemetrySdk

class OtelProvider {

    private val openTelemetry: OpenTelemetry
    private val tracer: Tracer

    init {
        openTelemetry = OpenTelemetrySdk.builder()
            .setPropagators(
                ContextPropagators.create(W3CTraceContextPropagator.getInstance())
            )
            .build()

        tracer = openTelemetry.getTracer(
            "com.safaricom.mxl.sdk",
            BuildConfig.SDK_VERSION
        )
    }

    fun newSpan(operationName: String = "http.client"): TraceContext {
        val span = tracer
            .spanBuilder(operationName)
            .setSpanKind(SpanKind.CLIENT)
            .startSpan()

        val ctx = span.spanContext

        val flags = if (ctx.isSampled) "01" else "00"
        val traceparentHeader = "00-${ctx.traceId}-${ctx.spanId}-$flags"

        return TraceContext(
            traceId           = ctx.traceId,
            spanId            = ctx.spanId,
            traceparentHeader = traceparentHeader,
            span              = span
        )
    }
}
