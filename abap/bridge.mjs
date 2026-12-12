import "./build/_top.mjs";
import { zcl_production_order } from "./build/project/zcl_production_order.clas.mjs";

globalThis.calculateRemaining = async (planned, produced) => {
    const result = await zcl_production_order.calculate_remaining({
        iv_planned: planned,
        iv_produced: produced
    });

    return String(result.get());
};
