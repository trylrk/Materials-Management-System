# UI/UX Pro Max Skills

> [!NOTE]
> Source: https://github.com/nextlevelbuilder/ui-ux-pro-max-skill
> This file contains comprehensive design intelligence instructions for building professional UI/UX.

Comprehensive design guide for web and mobile applications. Contains 50+ styles, 161 color palettes, 57 font pairings, 161 product types with reasoning rules, 99 UX guidelines, and 25 chart types across 10 technology stacks.

## Core Principles

### 1. Accessibility (CRITICAL)
- **Contrast**: Minimum 4.5:1 ratio for normal text (large text 3:1).
- **Focus States**: Visible focus rings on interactive elements (2–4px).
- **Alt Text**: Descriptive alt text for meaningful images.
- **Aria Labels**: Use `aria-label` for icon-only buttons.
- **Keyboard Nav**: Full keyboard support; tab order matches visual order.
- **Dynamic Type**: Support system text scaling.

### 2. Touch & Interaction (CRITICAL)
- **Touch Target Size**: Min 44×44pt (Apple) / 48×48dp (Material).
- **Touch Spacing**: Minimum 8px/8dp gap between touch targets.
- **Loading Feedback**: Disable buttons during async operations; show spinner/progress.
- **Standard Gestures**: Use platform-standard gestures; don't redefine them.
- **Haptic Feedback**: Use for confirmations and important actions.

### 3. Performance (HIGH)
- **Image Optimization**: WebP/AVIF, responsive images, lazy loading.
- **CLS (Cumulative Layout Shift)**: Reserve space for async content; declare width/height.
- **TTI (Time to Interactive)**: Bundle splitting, lazy load below-fold.
- **Virtualization**: Virtualize lists with 50+ items.

### 4. Style Selection (HIGH)
- **Style Match**: Match style to product type (Vibrant/Social, Professional/Fintech, etc.).
- **Typography & Color**: Base 16px, Line-height 1.5, Semantic color tokens.
- **Platform-Adaptive**: Respect platform idioms (iOS HIG vs Material).
- **Dark Mode**: Design light/dark variants together; avoid simple color inversion.

### 5. Layout & Responsive (HIGH)
- **Mobile-First**: Design for mobile first, then scale up.
- **8dp Grid**: Use 4pt/8dp incremental spacing system.
- **Visual Hierarchy**: Establish hierarchy via size, spacing, contrast.
- **Safe Areas**: Respect notch, Dynamic Island, and gesture bars.

## UI Elements Checklist

- [ ] **Icons**: No emojis as structural icons; use vector-based icons (Lucide, Icons-Vue, etc.).
- [ ] **Buttons**: Clear pressed feedback; stable interaction states (no layout shifts).
- [ ] **Forms**: Visible labels (not placeholder-only); inline validation on blur; helper text below complex fields.
- [ ] **Navigation**: Bottom nav max 5 items; current location highlighted; predictable back behavior.
- [ ] **Charts**: Match chart type to data; accessible colors; interactive legends.

## Design Patterns

### 1. Landing Pages
- **Hero**: Clear CTA; impactful visuals; high contrast.
- **Social Proof**: Testimonials, logos, or metrics to build trust.
- **Feature Grids**: Balanced spacing; clear icons and descriptions.

### 2. Dashboards
- **Sidebar**: Clear hierarchy; active state indicators.
- **Metric Cards**: Primary numbers highlighted; trend indicators; subtle borders/shadows.
- **Data Tables**: Striped rows; hover states; monospaced figures for numbers.

### 3. Mobile UI
- **Safe Zones**: Inset content from safe area boundaries.
- **Gestures**: Support swipe-back and pull-to-refresh where appropriate.
- **Inputs**: Min 44px height; correct keyboard types (email, tel, etc.).

---
*Installed: 2026-04-21*
