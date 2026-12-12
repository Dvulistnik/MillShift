CLASS zcl_production_order DEFINITION
  PUBLIC
  FINAL
  CREATE PUBLIC.

  PUBLIC SECTION.
    "! Calculates the remaining production quantity.
    "! Returns zero if the production plan is exceeded.
    "!
    "! @parameter iv_planned   | Planned production quantity
    "! @parameter iv_produced  | Actual production quantity
    "! @parameter rv_remaining | Remaining production quantity
    CLASS-METHODS calculate_remaining
      IMPORTING
        iv_planned          TYPE i
        iv_produced         TYPE i
      RETURNING
        VALUE(rv_remaining) TYPE i.
ENDCLASS.

CLASS zcl_production_order IMPLEMENTATION.
  METHOD calculate_remaining.
    rv_remaining = iv_planned - iv_produced.

    IF rv_remaining < 0.
      rv_remaining = 0.
    ENDIF.

  ENDMETHOD.

ENDCLASS.
