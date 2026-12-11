# Project 2 UI Revision Record

This document records UI changes that can be used as evidence for Report Section 1.1. It describes observable changes in the repository; it does not replace the student-authored explanation required by Section 1.2.

## Case 1: Product and stock forms lost input after validation errors

### Initial behavior

The product form and stock-movement form were shown with `JOptionPane.showConfirmDialog`. After the user pressed OK, the dialog closed before the service call completed. If validation failed, the error dialog appeared after the form had already closed, so the user had to reopen the form and re-enter the values.

### Expected behavior

The form should remain usable after a validation error. The entered values should still be visible so the user can correct one field instead of retyping the whole form.

### Change made

- `InventoryFrame.productForm` now keeps the same `JTextField` instances in a retry loop.
- `InventoryFrame.changeStock` uses the same retry behavior.
- `runAction` returns a boolean so the form knows whether the operation succeeded.

### Evidence

- Commit: `c478937 Preserve form input after validation errors`
- Manual check added to `docs/test-design.md`: form values remain visible after validation errors.

## Case 2: Selection-dependent actions were enabled without a selected product

### Initial behavior

The `Edit product`, `Delete product`, `Stock in`, and `Stock out` buttons were always enabled. With no table selection, clicking one of them produced a `Select a product first` dialog. This is avoidable feedback because the GUI already knows that no row is selected.

### Expected behavior

Actions that require a product row should be disabled until the user selects a row. `Add product` and `Refresh` should remain available.

### Change made

- Added persistent button fields for the four selection-dependent actions.
- Added a table selection listener.
- Added `updateActionState()` to enable or disable the actions based on the selected row.
- Added tooltips explaining that a product must be selected first.

### Evidence

- Issue: #6
- Before: `docs/screenshots/ui-actions-before.png`
- After: `docs/screenshots/ui-actions-after.png`
- Manual check: select a row and confirm the four actions become enabled.

## Report-writing boundary

Report Section 1.2 must be written by the students in their own words. This record supplies dates, code locations, commits, and screenshots, but not the student-authored explanation.
