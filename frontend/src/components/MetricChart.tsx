import {
  CartesianGrid,
  Line,
  LineChart,
  ReferenceLine,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { MetricConfig } from '@/lib/metrics';
import { formatTick, formatTimestamp } from '@/lib/format';
import type { Reading, TimeWindow } from '@/types';

interface MetricChartProps {
  metric: MetricConfig;
  data: Reading[];
  window: TimeWindow;
}

/** One time-series line chart for a single metric, with an optional threshold line. */
export function MetricChart({ metric, data, window }: MetricChartProps) {
  return (
    <div className="rounded-xl border border-gray-200 bg-white p-4">
      <div className="mb-3 flex items-baseline justify-between">
        <h3 className="text-sm font-semibold text-gray-900">{metric.label}</h3>
        <span className="text-xs font-medium text-gray-400">{metric.unit}</span>
      </div>

      {data.length === 0 ? (
        <div className="flex h-48 items-center justify-center text-sm text-gray-400">
          No readings in this window
        </div>
      ) : (
        <ResponsiveContainer width="100%" height={192}>
          <LineChart data={data} margin={{ top: 8, right: 12, bottom: 0, left: -12 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" vertical={false} />
            <XAxis
              dataKey="timestamp"
              tickFormatter={(value: string) => formatTick(value, window)}
              tick={{ fontSize: 11, fill: '#94a3b8' }}
              tickLine={false}
              axisLine={{ stroke: '#e2e8f0' }}
              minTickGap={32}
            />
            <YAxis
              tick={{ fontSize: 11, fill: '#94a3b8' }}
              tickLine={false}
              axisLine={false}
              width={44}
            />
            <Tooltip
              contentStyle={{
                borderRadius: 8,
                border: '1px solid #e2e8f0',
                boxShadow: '0 4px 12px rgb(0 0 0 / 0.05)',
                fontSize: 12,
              }}
              labelFormatter={(label) => formatTimestamp(String(label))}
              formatter={(value) => [`${Number(value).toFixed(2)} ${metric.unit}`, metric.label]}
            />
            {metric.threshold !== undefined && (
              <ReferenceLine
                y={metric.threshold}
                stroke="#ef4444"
                strokeDasharray="4 4"
                label={{
                  value: `threshold ${metric.threshold}${metric.unit}`,
                  position: 'insideTopRight',
                  fontSize: 10,
                  fill: '#ef4444',
                }}
              />
            )}
            <Line
              type="monotone"
              dataKey={metric.key}
              stroke={metric.color}
              strokeWidth={2}
              dot={false}
              activeDot={{ r: 4 }}
              isAnimationActive={false}
            />
          </LineChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
